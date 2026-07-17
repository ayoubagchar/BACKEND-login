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

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user){
        if(userRepository.findByUsername(user.getUsername()) !=null){
            return ResponseEntity.badRequest().body("Username already in use");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return ResponseEntity.ok(userRepository.save(user));

    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user){
        System.out.println("===== LOGIN CALLED =====");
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

            log.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("invalide username ou password");
        }
    }
}

