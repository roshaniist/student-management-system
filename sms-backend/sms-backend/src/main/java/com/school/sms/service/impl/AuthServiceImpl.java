
package com.school.sms.service.impl;

import com.school.sms.dto.auth.LoginRequest;
import com.school.sms.dto.auth.LoginResponse;
import com.school.sms.dto.auth.RegisterRequest;
import com.school.sms.entity.User;
import com.school.sms.enums.Role;
import com.school.sms.repository.UserRepository;
import com.school.sms.security.CustomUserDetailsService;
import com.school.sms.security.JwtUtil;
import com.school.sms.service.AuthService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            JwtUtil jwtUtil) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    // User Registration
    @Override
    public LoginResponse register(RegisterRequest request) {

        // Check duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email already registered"
            );
        }

        // Encrypt password
        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        // Create new user with default STUDENT role
        User user = new User(
                request.getFullName(),
                request.getEmail(),
                encodedPassword,
                Role.STUDENT
        );

        // Save user in database
        User savedUser = userRepository.save(user);

        // Load user details
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(
                        savedUser.getEmail()
                );

        // Generate JWT token
        String token = jwtUtil.generateToken(userDetails);

        return buildLoginResponse(
                savedUser,
                token,
                "Registration successful"
        );
    }

    // User Login
    @Override
    public LoginResponse login(LoginRequest request) {

        // Authenticate email and password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Find user from database
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        // Load user details
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(
                        user.getEmail()
                );

        // Generate JWT token
        String token = jwtUtil.generateToken(userDetails);

        return buildLoginResponse(
                user,
                token,
                "Login successful"
        );
    }

    // Prepare response
    private LoginResponse buildLoginResponse(
            User user,
            String token,
            String message) {

        LoginResponse response = new LoginResponse();

        response.setMessage(message);
        response.setToken(token);
        response.setUserId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().name());

        return response;
    }
}

//- AuthenticationManager verifies the email and password.
//        - UserRepository retrieves the user.
//        - JwtUtil generates the token.
//        - LoginResponse returns the token and user information.

//his class implements the two methods we defined in AuthService.java:
//        1. register() – creates a new user and encrypts their password.
//2. login() – verifies credentials and generates a JWT token.