
package com.school.sms.service;

import com.school.sms.dto.user.CreateUserRequest;
import com.school.sms.dto.user.CreateUserResponse;
import com.school.sms.dto.user.UserResponse;

import java.util.List;
import java.util.Map;

public interface AdminService {

    // Create Student, Teacher or Parent user account
    CreateUserResponse createUser(CreateUserRequest request);

    // Get all users
    List<UserResponse> getAllUsers();

    // Activate a user account
    void activateUser(Long userId);

    // Deactivate a user account
    void deactivateUser(Long userId);

    // Get overall school dashboard summary
    Map<String, Long> getDashboardSummary();
}
