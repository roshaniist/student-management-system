
package com.school.sms.service.impl;

import com.school.sms.dto.user.CreateUserRequest;
import com.school.sms.dto.user.CreateUserResponse;
import com.school.sms.dto.user.UserResponse;

import com.school.sms.entity.User;
import com.school.sms.entity.Student;
import com.school.sms.entity.Teacher;
import com.school.sms.entity.Parent;
import com.school.sms.entity.ClassRoom;

import com.school.sms.enums.Role;

import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.ResourceNotFoundException;

import com.school.sms.repository.ClassRoomRepository;
import com.school.sms.repository.ParentRepository;
import com.school.sms.repository.StudentRepository;
import com.school.sms.repository.TeacherRepository;
import com.school.sms.repository.UserRepository;

import com.school.sms.service.AdminService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ParentRepository parentRepository;
    private final ClassRoomRepository classRoomRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminServiceImpl(
            UserRepository userRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            ParentRepository parentRepository,
            ClassRoomRepository classRoomRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.parentRepository = parentRepository;
        this.classRoomRepository = classRoomRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ==================== CREATE USER ====================

    @Override
    public CreateUserResponse createUser(CreateUserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        Role role = request.getRole();

        if (role == null) {
            throw new BadRequestException("User role is required");
        }

        if (role == Role.ADMIN) {
            throw new BadRequestException(
                    "Admin cannot create another ADMIN account");
        }

        validateProfileDetails(request, role);

        // Create User
        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        // Create matching Profile
        switch (role) {

            case STUDENT:
                createStudentProfile(
                        request.getStudentDetails(),
                        savedUser
                );
                break;

            case TEACHER:
                createTeacherProfile(
                        request.getTeacherDetails(),
                        savedUser
                );
                break;

            case PARENT:
                createParentProfile(
                        request.getParentDetails(),
                        savedUser
                );
                break;

            default:
                throw new BadRequestException("Invalid user role");
        }

        return new CreateUserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getActive()
        );
    }

    // ==================== VALIDATE PROFILE DETAILS ====================

    private void validateProfileDetails(
            CreateUserRequest request,
            Role role) {

        switch (role) {

            case STUDENT:

                if (request.getStudentDetails() == null) {
                    throw new BadRequestException(
                            "Student details are required");
                }

                if (request.getTeacherDetails() != null
                        || request.getParentDetails() != null) {
                    throw new BadRequestException(
                            "Only student details are allowed for STUDENT role");
                }
                break;

            case TEACHER:

                if (request.getTeacherDetails() == null) {
                    throw new BadRequestException(
                            "Teacher details are required");
                }

                if (request.getStudentDetails() != null
                        || request.getParentDetails() != null) {
                    throw new BadRequestException(
                            "Only teacher details are allowed for TEACHER role");
                }
                break;

            case PARENT:

                if (request.getParentDetails() == null) {
                    throw new BadRequestException(
                            "Parent details are required");
                }

                if (request.getStudentDetails() != null
                        || request.getTeacherDetails() != null) {
                    throw new BadRequestException(
                            "Only parent details are allowed for PARENT role");
                }
                break;

            default:
                throw new BadRequestException("Invalid user role");
        }
    }

    // ==================== CREATE STUDENT PROFILE ====================

    private void createStudentProfile(
            CreateUserRequest.StudentDetails details,
            User user) {

        if (studentRepository.existsByAdmissionNumber(
                details.getAdmissionNumber())) {

            throw new BadRequestException(
                    "Admission number already exists");
        }

        if (details.getDateOfBirth() == null
                || !details.getDateOfBirth().isBefore(LocalDate.now())) {

            throw new BadRequestException(
                    "Date of birth must be in the past");
        }

        Parent parent = parentRepository.findById(details.getParentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parent not found with ID: "
                                        + details.getParentId()));

        ClassRoom classRoom = classRoomRepository.findById(
                        details.getClassRoomId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Classroom not found with ID: "
                                        + details.getClassRoomId()));

        if (!Boolean.TRUE.equals(parent.getActive())) {
            throw new BadRequestException(
                    "Cannot assign an inactive parent");
        }

        if (!Boolean.TRUE.equals(classRoom.getActive())) {
            throw new BadRequestException(
                    "Cannot assign an inactive classroom");
        }

        // Check classroom capacity
        long activeStudentCount = studentRepository
                .findByClassRoomId(classRoom.getId())
                .stream()
                .filter(student ->
                        Boolean.TRUE.equals(student.getActive()))
                .count();

        if (activeStudentCount >= classRoom.getCapacity()) {
            throw new BadRequestException(
                    "Classroom has reached its maximum capacity");
        }

        Student student = new Student();

        student.setAdmissionNumber(details.getAdmissionNumber());
        student.setDateOfBirth(details.getDateOfBirth());
        student.setUser(user);
        student.setParent(parent);
        student.setClassRoom(classRoom);
        student.setActive(true);

        studentRepository.save(student);
    }

    // ==================== CREATE TEACHER PROFILE ====================

    private void createTeacherProfile(
            CreateUserRequest.TeacherDetails details,
            User user) {

        if (teacherRepository.existsByEmployeeNumber(
                details.getEmployeeNumber())) {

            throw new BadRequestException(
                    "Employee number already exists");
        }

        if (details.getJoiningDate() == null
                || details.getJoiningDate().isAfter(LocalDate.now())) {

            throw new BadRequestException(
                    "Joining date cannot be null or in the future");
        }

        Teacher teacher = new Teacher();

        teacher.setEmployeeNumber(details.getEmployeeNumber());
        teacher.setQualification(details.getQualification());
        teacher.setSpecialization(details.getSpecialization());
        teacher.setJoiningDate(details.getJoiningDate());
        teacher.setUser(user);
        teacher.setActive(true);

        teacherRepository.save(teacher);
    }

    // ==================== CREATE PARENT PROFILE ====================

    private void createParentProfile(
            CreateUserRequest.ParentDetails details,
            User user) {

        Parent parent = new Parent();

        parent.setOccupation(details.getOccupation());
        parent.setAlternatePhoneNumber(
                details.getAlternatePhoneNumber());
        parent.setUser(user);
        parent.setActive(true);

        parentRepository.save(parent);
    }

    // ==================== GET ALL USERS ====================

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getRole(),
                        user.getActive()
                ))
                .toList();
    }

    // ==================== ACTIVATE USER ====================

    @Override
    public void activateUser(Long userId) {

        User user = getUser(userId);

        user.setActive(true);

        // Activate matching profile
        updateProfileStatus(user, true);

        userRepository.save(user);
    }

    // ==================== DEACTIVATE USER ====================

    @Override
    public void deactivateUser(Long userId) {

        User user = getUser(userId);

        user.setActive(false);

        // Deactivate matching profile
        updateProfileStatus(user, false);

        userRepository.save(user);
    }

    // ==================== UPDATE PROFILE STATUS ====================

    private void updateProfileStatus(User user, boolean active) {

        switch (user.getRole()) {

            case STUDENT:

                studentRepository.findByUserId(user.getId())
                        .ifPresent(student ->
                                student.setActive(active));
                break;

            case TEACHER:

                teacherRepository.findByUserId(user.getId())
                        .ifPresent(teacher ->
                                teacher.setActive(active));
                break;

            case PARENT:

                parentRepository.findByUserId(user.getId())
                        .ifPresent(parent ->
                                parent.setActive(active));
                break;

            case ADMIN:
                // No separate ADMIN profile exists.
                break;

            default:
                throw new BadRequestException("Invalid user role");
        }
    }

    // ==================== FIND USER ====================

    private User getUser(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + userId));
    }

    // ==================== DASHBOARD SUMMARY ====================

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getDashboardSummary() {

        Map<String, Long> summary = new LinkedHashMap<>();

        summary.put("totalStudents", studentRepository.count());
        summary.put("totalTeachers", teacherRepository.count());
        summary.put("totalParents", parentRepository.count());
        summary.put("totalClassRooms", classRoomRepository.count());

        return summary;
    }
}
