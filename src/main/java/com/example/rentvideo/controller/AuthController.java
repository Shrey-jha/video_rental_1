package com.example.rentvideo.controller;

import com.example.rentvideo.dto.UserRegistrationDTO;
import com.example.rentvideo.dto.UserResponseDTO;
import com.example.rentvideo.model.User;
import com.example.rentvideo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@RequestBody UserRegistrationDTO registrationDto) {
        UserResponseDTO registeredUser = userService.registerUser(registrationDto);
        return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
    }

    // Secured endpoint: client must provide valid Basic Auth credentials
    @GetMapping("/login")
    public ResponseEntity<String> login(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok("Welcome, " + userDetails.getUsername() + "! Authentication successful.");
    }
}
