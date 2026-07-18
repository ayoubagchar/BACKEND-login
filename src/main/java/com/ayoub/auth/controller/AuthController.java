    package com.ayoub.auth.controller;

    import com.ayoub.auth.configuration.JwtUtils;
    import com.ayoub.auth.entity.User;
    import com.ayoub.auth.repository.UserRepository;
    import lombok.RequiredArgsConstructor;
    import lombok.extern.slf4j.Slf4j;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.authentication.AuthenticationManager;
    import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
    import org.springframework.security.core.Authentication;
    import org.springframework.security.core.AuthenticationException;
    import org.springframework.security.crypto.password.PasswordEncoder;
    import org.springframework.web.bind.annotation.PostMapping;
    import org.springframework.web.bind.annotation.RequestBody;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RestController;
    import com.ayoub.auth.dto.ForgotPasswordRequest;
    import com.ayoub.auth.dto.ResetPasswordRequest;
    import com.ayoub.auth.service.PasswordResetService;

    import java.util.HashMap;
    import java.util.Map;

    @RestController
    @RequestMapping("/api/auth")
    @RequiredArgsConstructor
    @Slf4j
    public class AuthController {
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtUtils jwtUtils;
        private final AuthenticationManager authenticationManager;
        private final PasswordResetService passwordResetService;


        @PostMapping("/register")
        public ResponseEntity<?> register(@RequestBody User user) {

            if (userRepository.findByUsername(user.getUsername()) != null) {
                return ResponseEntity.badRequest().body("Username already in use");
            }

            if (userRepository.findByEmail(user.getEmail()).isPresent()) {
                return ResponseEntity.badRequest().body("Email already in use");
            }

            user.setPassword(passwordEncoder.encode(user.getPassword()));

            // Normaliser le rôle : ADMIN, RECRUITER, CANDIDATE
            String userRole = user.getRole();
            if (userRole == null || userRole.trim().isEmpty()) {
                user.setRole("ROLE_CANDIDATE");
            } else {
                String cleanRole = userRole.trim().toUpperCase();
                if (cleanRole.equals("ADMIN") || cleanRole.equals("ROLE_ADMIN")) {
                    user.setRole("ROLE_ADMIN");
                } else if (cleanRole.equals("RECRUITER") || cleanRole.equals("ROLE_RECRUITER")) {
                    user.setRole("ROLE_RECRUITER");
                } else if (cleanRole.equals("CANDIDATE") || cleanRole.equals("ROLE_CANDIDATE")) {
                    user.setRole("ROLE_CANDIDATE");
                } else {
                    return ResponseEntity.badRequest().body("Invalid role. Allowed roles: ADMIN, RECRUITER, CANDIDATE");
                }
            }

            return ResponseEntity.ok(userRepository.save(user));
        }
        @PostMapping("/login")
        public ResponseEntity<?> login(@RequestBody User user){
            try{
                Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getUsername() , user.getPassword()));
                if(authentication.isAuthenticated()){
                    Map<String, Object> authdate = new HashMap<>();
                    authdate.put("token" , jwtUtils.generateToken(user.getUsername()));
                    authdate.put("type" , "bearer");
                    return ResponseEntity.ok(authdate);
                }
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("invalide username && password");
            }catch (AuthenticationException e){
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(e.getClass().getSimpleName() + " : " + e.getMessage());
            }       
        }
        @PostMapping("/forgot-password")
        public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
            try {
                passwordResetService.forgotPassword(request.getEmail());
                Map<String, String> response = new HashMap<>();
                response.put("message", "New password has been sent to your email");
                return ResponseEntity.ok(response);
            } catch (RuntimeException e) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
        }
        @PostMapping("/reset-password")
        public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {

            passwordResetService.resetPassword(
                    request.getToken(),
                    request.getNewPassword()
            );

            return ResponseEntity.ok("Password updated successfully");
        }
    }

