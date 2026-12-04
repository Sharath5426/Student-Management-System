package com.sharath.studentmanagementsystem.controller;

import com.sharath.studentmanagementsystem.dto.LoginRequest;
import com.sharath.studentmanagementsystem.dto.LoginResponse;
import com.sharath.studentmanagementsystem.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                loginRequest.getUsername(),
                                loginRequest.getPassword()
                        )
                );

        String token = jwtUtil.generateToken(authentication.getName());

        return ResponseEntity.ok(new LoginResponse(token));
    }

        @ExceptionHandler(BadCredentialsException.class)
        public ResponseEntity<Map<String, String>> invalidCredentials() {
                return ResponseEntity.status(401)
                                .body(Map.of("message", "Invalid username or password"));
        }
}