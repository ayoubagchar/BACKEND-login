package com.ayoub.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class TestRoleController {

    @GetMapping("/api/admin/test")
    public ResponseEntity<?> testAdmin() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Access Granted: Admin role verified");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/recruiter/test")
    public ResponseEntity<?> testRecruiter() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Access Granted: Recruiter role verified");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/candidate/test")
    public ResponseEntity<?> testCandidate() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Access Granted: Candidate role verified");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/test/authenticated")
    public ResponseEntity<?> testAuthenticated() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Access Granted: Authenticated user verified");
        return ResponseEntity.ok(response);
    }
}
