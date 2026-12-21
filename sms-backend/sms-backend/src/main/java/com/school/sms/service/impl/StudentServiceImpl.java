
package com.school.sms.service.impl;

import com.school.sms.dto.student.StudentRequest;
import com.school.sms.dto.student.StudentResponse;
import com.school.sms.entity.ClassRoom;
import com.school.sms.entity.Parent;
import com.school.sms.entity.Student;
import com.school.sms.entity.User;
import com.school.sms.enums.Role;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.ClassRoomRepository;
import com.school.sms.repository.ParentRepository;
import com.school.sms.repository.StudentRepository;
import com.school.sms.repository.UserRepository;
import com.school.sms.service.StudentService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final ParentRepository parentRepository;
    private final ClassRoomRepository classRoomRepository;

    public StudentServiceImpl(
            StudentRepository studentRepository,
            UserRepository userRepository,
            ParentRepository parentRepository,
            ClassRoomRepository classRoomRepository) {

        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.parentRepository = parentRepository;
        this.classRoomRepository = classRoomRepository;
    }

    // ==================== CREATE STUDENT ====================

    @Override
    public StudentResponse createStudent(StudentRequest request) {

        if (studentRepository.existsByAdmissionNumber(
                request.getAdmissionNumber())) {

            throw new BadRequestException(
                    "Admission number already exists");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getRole() != Role.STUDENT) {
            throw new BadRequestException(
                    "User must have STUDENT role");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new BadRequestException(
                    "User account is inactive");
        }

        if (studentRepository.existsByUserId(request.getUserId())) {
            throw new BadRequestException(
                    "Student profile already exists for this user");
        }

        ClassRoom classRoom = classRoomRepository
                .findById(request.getClassRoomId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Classroom not found"));

        if (!Boolean.TRUE.equals(classRoom.getActive())) {
            throw new BadRequestException("Classroom is inactive");
        }

        long currentStudents = studentRepository
                .findByClassRoomId(classRoom.getId())
                .stream()
                .filter(student ->
                        Boolean.TRUE.equals(student.getActive()))
                .count();

        if (currentStudents >= classRoom.getCapacity()) {
            throw new BadRequestException(
                    "Classroom capacity is full");
        }

        // Parent is mandatory
        Parent parent = parentRepository
                .findById(request.getParentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Parent not found"));

        if (!Boolean.TRUE.equals(parent.getActive())) {
            throw new BadRequestException("Parent is inactive");
        }

        Student student = new Student();

        student.setAdmissionNumber(request.getAdmissionNumber());
        student.setDateOfBirth(request.getDateOfBirth());
        student.setUser(user);
        student.setParent(parent);
        student.setClassRoom(classRoom);
        student.setActive(true);

        Student savedStudent = studentRepository.save(student);

        return mapToResponse(savedStudent);
    }

    // ==================== GET ALL STUDENTS ====================

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==================== GET STUDENT BY ID ====================

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long studentId) {

        Student student = getStudentEntity(studentId);

        return mapToResponse(student);
    }

    // ==================== GET STUDENT ENTITY BY ID ====================

    @Override
    @Transactional(readOnly = true)
    public Student getStudentEntityById(Long studentId) {

        return getStudentEntity(studentId);
    }

    // ==================== CHECK PARENT-CHILD RELATIONSHIP ====================

    @Override
    @Transactional(readOnly = true)
    public boolean isStudentLinkedToParent(
            Long studentId,
            Long parentId) {

        Student student = getStudentEntity(studentId);

        return student.getParent() != null
                && student.getParent().getId().equals(parentId);
    }

    // ==================== UPDATE STUDENT ====================

    @Override
    public StudentResponse updateStudent(
            Long studentId,
            StudentRequest request) {

        Student student = getStudentEntity(studentId);

        if (!student.getAdmissionNumber().equals(
                request.getAdmissionNumber())
                && studentRepository.existsByAdmissionNumber(
                request.getAdmissionNumber())) {

            throw new BadRequestException(
                    "Admission number already exists");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getRole() != Role.STUDENT) {
            throw new BadRequestException(
                    "User must have STUDENT role");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new BadRequestException(
                    "User account is inactive");
        }

        Student existingStudent = studentRepository
                .findByUserId(request.getUserId())
                .orElse(null);

        if (existingStudent != null
                && !existingStudent.getId().equals(studentId)) {

            throw new BadRequestException(
                    "Student profile already exists for this user");
        }

        ClassRoom classRoom = classRoomRepository
                .findById(request.getClassRoomId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Classroom not found"));

        if (!Boolean.TRUE.equals(classRoom.getActive())) {
            throw new BadRequestException("Classroom is inactive");
        }

        if (!student.getClassRoom().getId().equals(classRoom.getId())) {

            long currentStudents = studentRepository
                    .findByClassRoomId(classRoom.getId())
                    .stream()
                    .filter(currentStudent ->
                            Boolean.TRUE.equals(currentStudent.getActive()))
                    .count();

            if (currentStudents >= classRoom.getCapacity()) {
                throw new BadRequestException(
                        "Classroom capacity is full");
            }
        }

        // Parent is mandatory
        Parent parent = parentRepository
                .findById(request.getParentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Parent not found"));

        if (!Boolean.TRUE.equals(parent.getActive())) {
            throw new BadRequestException("Parent is inactive");
        }

        student.setAdmissionNumber(request.getAdmissionNumber());
        student.setDateOfBirth(request.getDateOfBirth());
        student.setUser(user);
        student.setParent(parent);
        student.setClassRoom(classRoom);

        Student updatedStudent = studentRepository.save(student);

        return mapToResponse(updatedStudent);
    }

    // ==================== DEACTIVATE STUDENT ====================

    @Override
    public void deactivateStudent(Long studentId) {

        Student student = getStudentEntity(studentId);

        student.setActive(false);

        studentRepository.save(student);
    }

    // ==================== GET ACTIVE STUDENTS ====================

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getActiveStudents() {

        return studentRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==================== GET STUDENTS BY CLASSROOM ====================

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getStudentsByClassRoom(
            Long classRoomId) {

        ClassRoom classRoom = classRoomRepository
                .findById(classRoomId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Classroom not found"));

        return studentRepository.findByClassRoomId(classRoom.getId())
                .stream()
                .filter(student ->
                        Boolean.TRUE.equals(student.getActive()))
                .map(this::mapToResponse)
                .toList();
    }

    // ==================== PRIVATE HELPER METHODS ====================

    private Student getStudentEntity(Long studentId) {

        return studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));
    }



    // ==================== GET STUDENTS BY PARENT ====================

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getStudentsByParent(Long parentId) {

        // Find all students linked to this parent
        return studentRepository.findByParentId(parentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==================== GET STUDENTS BY TEACHER AND CLASSROOM ====================

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getStudentsByTeacherAndClassRoom(
            Long teacherId,
            Long classRoomId) {

        // Verify that the classroom is assigned to this teacher
        boolean assigned = classRoomRepository
                .findByTeachers_IdAndActiveTrue(teacherId)
                .stream()
                .anyMatch(classRoom ->
                        classRoom.getId().equals(classRoomId));

        if (!assigned) {
            throw new BadRequestException(
                    "You are not assigned to this classroom");
        }

        // Get active students from the assigned classroom
        return studentRepository.findByClassRoomId(classRoomId)
                .stream()
                .filter(student ->
                        Boolean.TRUE.equals(student.getActive()))
                .map(this::mapToResponse)
                .toList();
    }


    // ==================== ENTITY TO DTO MAPPING ====================

    private StudentResponse mapToResponse(Student student) {

        StudentResponse response = new StudentResponse();

        response.setId(student.getId());
        response.setAdmissionNumber(student.getAdmissionNumber());
        response.setStudentName(student.getUser().getFullName());
        response.setDateOfBirth(student.getDateOfBirth());

        // User ID
        response.setUserId(student.getUser().getId());

        // Parent details
        if (student.getParent() != null) {

            response.setParentId(student.getParent().getId());

            response.setParentName(
                    student.getParent().getUser().getFullName()
            );
        }

        // Classroom ID and details
        response.setClassRoomId(student.getClassRoom().getId());

        response.setClassName(
                student.getClassRoom().getClassName());

        response.setSection(
                student.getClassRoom().getSection());

        response.setAcademicYear(
                student.getClassRoom().getAcademicYear());

        response.setActive(student.getActive());

        return response;
    }
}
