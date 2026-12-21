
package com.school.sms.service.impl;

import com.school.sms.dto.teacher.TeacherRequest;
import com.school.sms.dto.teacher.TeacherResponse;
import com.school.sms.entity.Teacher;
import com.school.sms.entity.User;
import com.school.sms.enums.Role;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.TeacherRepository;
import com.school.sms.repository.UserRepository;
import com.school.sms.service.TeacherService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;

    public TeacherServiceImpl(
            TeacherRepository teacherRepository,
            UserRepository userRepository) {

        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
    }

    // ==================== CREATE TEACHER ====================

    @Override
    public TeacherResponse createTeacher(TeacherRequest request) {

        if (teacherRepository.existsByEmployeeNumber(
                request.getEmployeeNumber())) {

            throw new BadRequestException(
                    "Employee number already exists");
        }

        User user = getTeacherUser(request.getUserId());

        validateJoiningDate(request.getJoiningDate());

        if (teacherRepository.existsByUserId(user.getId())) {
            throw new BadRequestException(
                    "Teacher profile already exists for this user");
        }

        Teacher teacher = new Teacher();

        teacher.setEmployeeNumber(request.getEmployeeNumber());
        teacher.setQualification(request.getQualification());
        teacher.setSpecialization(request.getSpecialization());
        teacher.setJoiningDate(request.getJoiningDate());
        teacher.setUser(user);
        teacher.setActive(true);

        Teacher savedTeacher = teacherRepository.save(teacher);

        return mapToResponse(savedTeacher);
    }

    // ==================== GET ALL TEACHERS ====================

    @Override
    @Transactional(readOnly = true)
    public List<TeacherResponse> getAllTeachers() {

        return teacherRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==================== GET TEACHER BY ID ====================

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getTeacherById(Long teacherId) {

        Teacher teacher = getTeacher(teacherId);

        return mapToResponse(teacher);
    }

    // ==================== UPDATE TEACHER ====================

    @Override
    public TeacherResponse updateTeacher(
            Long teacherId,
            TeacherRequest request) {

        Teacher teacher = getTeacher(teacherId);

        if (!teacher.getEmployeeNumber().equals(
                request.getEmployeeNumber())
                && teacherRepository.existsByEmployeeNumber(
                request.getEmployeeNumber())) {

            throw new BadRequestException(
                    "Employee number already exists");
        }

        User user = getTeacherUser(request.getUserId());

        validateJoiningDate(request.getJoiningDate());

        teacherRepository.findByUserId(user.getId())
                .ifPresent(existingTeacher -> {
                    if (!existingTeacher.getId().equals(teacherId)) {
                        throw new BadRequestException(
                                "Teacher profile already exists for this user");
                    }
                });

        teacher.setEmployeeNumber(request.getEmployeeNumber());
        teacher.setQualification(request.getQualification());
        teacher.setSpecialization(request.getSpecialization());
        teacher.setJoiningDate(request.getJoiningDate());
        teacher.setUser(user);

        Teacher updatedTeacher = teacherRepository.save(teacher);

        return mapToResponse(updatedTeacher);
    }

    // ==================== DEACTIVATE TEACHER ====================

    @Override
    public void deactivateTeacher(Long teacherId) {

        Teacher teacher = getTeacher(teacherId);

        teacher.setActive(false);
        teacherRepository.save(teacher);

        User user = teacher.getUser();
        user.setActive(false);
        userRepository.save(user);
    }

    // ==================== ACTIVATE TEACHER ====================

    @Override
    public void activateTeacher(Long teacherId) {

        Teacher teacher = getTeacher(teacherId);

        teacher.setActive(true);
        teacherRepository.save(teacher);

        User user = teacher.getUser();
        user.setActive(true);
        userRepository.save(user);
    }

    // ==================== GET ACTIVE TEACHERS ====================

    @Override
    @Transactional(readOnly = true)
    public List<TeacherResponse> getActiveTeachers() {

        return teacherRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==================== GET MY PROFILE ====================

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getMyProfile(Long userId) {

        Teacher teacher = teacherRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Teacher profile not found"));

        if (!Boolean.TRUE.equals(teacher.getActive())) {
            throw new BadRequestException(
                    "Teacher account is inactive");
        }

        return mapToResponse(teacher);
    }

    // ==================== PRIVATE HELPER METHODS ====================

    // Find teacher by ID
    private Teacher getTeacher(Long teacherId) {

        return teacherRepository.findById(teacherId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Teacher not found with ID: " + teacherId));
    }

    // Find and validate teacher user account
    private User getTeacherUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + userId));

        if (user.getRole() != Role.TEACHER) {
            throw new BadRequestException(
                    "User must have TEACHER role");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new BadRequestException(
                    "User account is inactive");
        }

        return user;
    }

    // Validate joining date
    private void validateJoiningDate(LocalDate joiningDate) {

        if (joiningDate == null) {
            throw new BadRequestException(
                    "Joining date is required");
        }

        if (joiningDate.isAfter(LocalDate.now())) {
            throw new BadRequestException(
                    "Joining date cannot be in the future");
        }
    }

    // Convert Teacher entity to TeacherResponse DTO
    private TeacherResponse mapToResponse(Teacher teacher) {

        TeacherResponse response = new TeacherResponse();

        response.setId(teacher.getId());
        response.setEmployeeNumber(teacher.getEmployeeNumber());
        response.setQualification(teacher.getQualification());
        response.setSpecialization(teacher.getSpecialization());
        response.setJoiningDate(teacher.getJoiningDate());

        response.setUserId(teacher.getUser().getId());
        response.setTeacherName(teacher.getUser().getFullName());
        response.setEmail(teacher.getUser().getEmail());

        response.setActive(teacher.getActive());

        return response;
    }
}
