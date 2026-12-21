
package com.school.sms.service;

import com.school.sms.dto.teacher.TeacherRequest;
import com.school.sms.dto.teacher.TeacherResponse;

import java.util.List;

public interface TeacherService {

    // Add new teacher
    TeacherResponse createTeacher(TeacherRequest request);

    // Get all teachers
    List<TeacherResponse> getAllTeachers();

    // Get teacher by ID
    TeacherResponse getTeacherById(Long teacherId);

    // Update teacher details
    TeacherResponse updateTeacher(
            Long teacherId,
            TeacherRequest request
    );

    // Deactivate teacher
    void deactivateTeacher(Long teacherId);

    // Activate teacher
    void activateTeacher(Long teacherId);

    // Get active teachers
    List<TeacherResponse> getActiveTeachers();

    // Get currently logged-in teacher's profile
    TeacherResponse getMyProfile(Long userId);
}
