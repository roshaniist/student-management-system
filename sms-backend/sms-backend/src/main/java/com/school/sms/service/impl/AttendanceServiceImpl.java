
package com.school.sms.service.impl;

import com.school.sms.dto.attendance.AttendanceRequest;
import com.school.sms.dto.attendance.AttendanceResponse;
import com.school.sms.entity.Attendance;
import com.school.sms.entity.Student;
import com.school.sms.entity.Teacher;
import com.school.sms.entity.User;
import com.school.sms.enums.AttendanceStatus;
import com.school.sms.enums.Role;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.AttendanceRepository;
import com.school.sms.repository.StudentRepository;
import com.school.sms.repository.TeacherRepository;
import com.school.sms.security.CurrentUserService;
import com.school.sms.service.AttendanceService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CurrentUserService currentUserService;

    public AttendanceServiceImpl(
            AttendanceRepository attendanceRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            CurrentUserService currentUserService) {

        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.currentUserService = currentUserService;
    }

    // Mark attendance - Admin or assigned teacher
    @Override
    public AttendanceResponse markAttendance(AttendanceRequest request) {

        Student student = getActiveStudent(request.getStudentId());

        validateManagementAccess(student);

        return attendanceRepository.findByStudentIdAndAttendanceDate(
                        request.getStudentId(),
                        request.getAttendanceDate())
                .map(existingAttendance -> {

                    if (Boolean.TRUE.equals(existingAttendance.getActive())) {
                        throw new BadRequestException(
                                "Attendance already marked for this student on this date");
                    }

                    // Reactivate previously deactivated attendance
                    existingAttendance.setActive(true);
                    existingAttendance.setStudent(student);
                    existingAttendance.setAttendanceDate(request.getAttendanceDate());
                    existingAttendance.setStatus(request.getStatus());
                    existingAttendance.setRemarks(request.getRemarks());

                    Attendance restoredAttendance =
                            attendanceRepository.save(existingAttendance);

                    return mapToResponse(restoredAttendance);
                })
                .orElseGet(() -> {

                    Attendance attendance = new Attendance();

                    attendance.setStudent(student);
                    attendance.setAttendanceDate(request.getAttendanceDate());
                    attendance.setStatus(request.getStatus());
                    attendance.setRemarks(request.getRemarks());
                    attendance.setActive(true);

                    Attendance savedAttendance =
                            attendanceRepository.save(attendance);

                    return mapToResponse(savedAttendance);
                });
    }

    // Get all active attendance - Admin or assigned teacher
    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAllAttendance() {

        User currentUser = getCurrentActiveUser();
        Teacher teacher = getTeacherIfRequired(currentUser);

        return attendanceRepository.findByActiveTrue()
                .stream()
                .filter(attendance ->
                        hasManagementAccess(
                                currentUser,
                                teacher,
                                attendance.getStudent()))
                .map(this::mapToResponse)
                .toList();
    }

    // Get attendance by ID
    @Override
    @Transactional(readOnly = true)
    public AttendanceResponse getAttendanceById(Long attendanceId) {

        Attendance attendance = getAttendanceEntity(attendanceId);

        validateReadAccess(attendance.getStudent());

        return mapToResponse(attendance);
    }

    // Update attendance - Admin or assigned teacher
    @Override
    public AttendanceResponse updateAttendance(
            Long attendanceId,
            AttendanceRequest request) {

        Attendance attendance = getAttendanceEntity(attendanceId);

        // Check access to existing student's attendance
        validateManagementAccess(attendance.getStudent());

        Student student = getActiveStudent(request.getStudentId());

        // Check access to the new student's classroom
        validateManagementAccess(student);

        boolean studentOrDateChanged =
                !attendance.getStudent().getId().equals(request.getStudentId())
                        || !attendance.getAttendanceDate().equals(
                        request.getAttendanceDate());

        if (studentOrDateChanged &&
                attendanceRepository.existsByStudentIdAndAttendanceDate(
                        request.getStudentId(),
                        request.getAttendanceDate())) {

            throw new BadRequestException(
                    "Attendance already exists for this student on this date");
        }

        attendance.setStudent(student);
        attendance.setAttendanceDate(request.getAttendanceDate());
        attendance.setStatus(request.getStatus());
        attendance.setRemarks(request.getRemarks());

        Attendance updatedAttendance =
                attendanceRepository.save(attendance);

        return mapToResponse(updatedAttendance);
    }

    // Soft delete attendance - Admin or assigned teacher
    @Override
    public void deleteAttendance(Long attendanceId) {

        Attendance attendance = getAttendanceEntity(attendanceId);

        validateManagementAccess(attendance.getStudent());

        attendance.setActive(false);

        attendanceRepository.save(attendance);
    }

    // Get attendance by student
    // Admin, assigned teacher or the student themselves
    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceByStudent(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        validateReadAccess(student);

        return attendanceRepository.findByStudentIdAndActiveTrue(studentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get attendance by date - Admin or assigned teacher
    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceByDate(LocalDate date) {

        User currentUser = getCurrentActiveUser();
        Teacher teacher = getTeacherIfRequired(currentUser);

        return attendanceRepository.findByAttendanceDateAndActiveTrue(date)
                .stream()
                .filter(attendance ->
                        hasManagementAccess(
                                currentUser,
                                teacher,
                                attendance.getStudent()))
                .map(this::mapToResponse)
                .toList();
    }

    // Get attendance by status - Admin or assigned teacher
    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceByStatus(
            AttendanceStatus status) {

        User currentUser = getCurrentActiveUser();
        Teacher teacher = getTeacherIfRequired(currentUser);

        return attendanceRepository.findByStatusAndActiveTrue(status)
                .stream()
                .filter(attendance ->
                        hasManagementAccess(
                                currentUser,
                                teacher,
                                attendance.getStudent()))
                .map(this::mapToResponse)
                .toList();
    }

    // Find active student
    private Student getActiveStudent(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        if (!Boolean.TRUE.equals(student.getActive())) {
            throw new BadRequestException(
                    "Cannot manage attendance for an inactive student");
        }

        return student;
    }

    // Get authenticated active user
    private User getCurrentActiveUser() {

        User currentUser = currentUserService.getCurrentUser();

        if (!Boolean.TRUE.equals(currentUser.getActive())) {
            throw new BadRequestException(
                    "Inactive users cannot access attendance");
        }

        return currentUser;
    }

    // Get teacher profile if the authenticated user is a teacher
    private Teacher getTeacherIfRequired(User currentUser) {

        if (currentUser.getRole() == Role.ADMIN) {
            return null;
        }

        if (currentUser.getRole() != Role.TEACHER) {
            throw new BadRequestException(
                    "You are not authorized to perform this operation");
        }

        Teacher teacher = teacherRepository.findByUserId(currentUser.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Teacher profile not found"));

        if (!Boolean.TRUE.equals(teacher.getActive())) {
            throw new BadRequestException(
                    "Inactive teachers cannot manage attendance");
        }

        return teacher;
    }

    // Validate write access - Admin or assigned teacher
    private void validateManagementAccess(Student student) {

        User currentUser = getCurrentActiveUser();
        Teacher teacher = getTeacherIfRequired(currentUser);

        if (!hasManagementAccess(currentUser, teacher, student)) {
            throw new BadRequestException(
                    "You are not authorized to manage attendance "
                            + "for this student's classroom");
        }
    }

    // Validate read access - Admin, assigned teacher or own student record
    private void validateReadAccess(Student student) {

        User currentUser = getCurrentActiveUser();

        if (currentUser.getRole() == Role.STUDENT) {

            if (student.getUser() == null ||
                    !student.getUser().getId().equals(currentUser.getId())) {

                throw new BadRequestException(
                        "You can only access your own attendance");
            }

            return;
        }

        Teacher teacher = getTeacherIfRequired(currentUser);

        if (!hasManagementAccess(currentUser, teacher, student)) {
            throw new BadRequestException(
                    "You are not authorized to view this attendance");
        }
    }

    // Check Admin or teacher classroom assignment
    private boolean hasManagementAccess(
            User currentUser,
            Teacher teacher,
            Student student) {

        // Admin can access all students
        if (currentUser.getRole() == Role.ADMIN) {
            return true;
        }

        if (currentUser.getRole() != Role.TEACHER
                || teacher == null
                || student.getClassRoom() == null) {
            return false;
        }

        Long studentClassRoomId = student.getClassRoom().getId();

        return teacher.getClassRooms()
                .stream()
                .anyMatch(classRoom ->
                        classRoom.getId().equals(studentClassRoomId));
    }

    // Find active attendance by ID
    private Attendance getAttendanceEntity(Long attendanceId) {

        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Attendance not found with ID: " + attendanceId));

        if (!Boolean.TRUE.equals(attendance.getActive())) {
            throw new ResourceNotFoundException(
                    "Attendance not found with ID: " + attendanceId);
        }

        return attendance;
    }

    // Convert entity into response DTO
    private AttendanceResponse mapToResponse(Attendance attendance) {

        AttendanceResponse response = new AttendanceResponse();

        response.setId(attendance.getId());
        response.setStudentId(attendance.getStudent().getId());
        response.setStudentName(
                attendance.getStudent().getUser().getFullName());

        response.setAttendanceDate(attendance.getAttendanceDate());
        response.setStatus(attendance.getStatus());
        response.setRemarks(attendance.getRemarks());

        return response;
    }
}
