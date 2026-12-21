
package com.school.sms.security;

import com.school.sms.entity.User;
import com.school.sms.entity.Student;
import com.school.sms.entity.Parent;
import com.school.sms.entity.Teacher;

import com.school.sms.repository.UserRepository;
import com.school.sms.repository.StudentRepository;
import com.school.sms.repository.ParentRepository;
import com.school.sms.repository.TeacherRepository;

import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.exception.UnauthorizedException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ParentRepository parentRepository;
    private final TeacherRepository teacherRepository;

    public CurrentUserService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            ParentRepository parentRepository,
            TeacherRepository teacherRepository) {

        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.parentRepository = parentRepository;
        this.teacherRepository = teacherRepository;
    }

    // Get currently logged-in user
    public User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new UnauthorizedException("User is not authenticated");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    // Get currently logged-in student's profile
    public Student getCurrentStudent() {

        User user = getCurrentUser();

        return studentRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student profile not found"));
    }

    // Get currently logged-in parent's profile
    public Parent getCurrentParent() {

        User user = getCurrentUser();

        return parentRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parent profile not found"));
    }

    // Get currently logged-in teacher's profile
    public Teacher getCurrentTeacher() {

        User user = getCurrentUser();

        return teacherRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Teacher profile not found"));
    }
}
