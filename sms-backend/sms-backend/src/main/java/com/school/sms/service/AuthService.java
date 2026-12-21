
package com.school.sms.service;

import com.school.sms.dto.auth.LoginRequest;
import com.school.sms.dto.auth.LoginResponse;
import com.school.sms.dto.auth.RegisterRequest;

public interface AuthService {

    // Register a new user
    LoginResponse register(RegisterRequest request);

    // Authenticate an existing user
    LoginResponse login(LoginRequest request);
}

//AuthService defines the operations related to user authentication.
//
//For our Student Management System, it will handle:
//        - User registration.
//        - User login.
//        - Authentication-related business logic.
//We use an interface so that the controller depends on the service contract, not its implementation.