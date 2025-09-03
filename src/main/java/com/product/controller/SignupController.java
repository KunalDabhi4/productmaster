package com.product.controller;

import com.product.entity.Signup;
import com.product.service.SignupService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/signup")
public class SignupController {

    @Autowired
    private SignupService signupService;

    @PostMapping("/save")
    public ResponseEntity<String> saveUser(@RequestBody Signup signup) {
        // Check if email is already in use
        if (signupService.existsByEmail(signup.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already used");
        }

        // Proceed with saving the user
        signup.setCreatedOn(LocalDateTime.now());
        signupService.saveUser(signup);
        return ResponseEntity.ok("Signup successful");
    }
    
    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody Signup loginData, HttpSession session) {
        Signup userByEmail = signupService.findByEmail(loginData.getEmail());

        if (userByEmail == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password");
        } else if (!userByEmail.getPassword().equals(loginData.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid password");
        } else {
            session.setAttribute("username", userByEmail.getUsername()); // ✅ save username to session
            return ResponseEntity.ok("Login successful");
        }
    }

    // ✅ Endpoint to get logged-in username
    @GetMapping("/getUsername")
    public ResponseEntity<String> getUsername(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username != null) {
            return ResponseEntity.ok(username);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No user logged in");
        }
    }
}

