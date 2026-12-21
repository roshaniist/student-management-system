
package com.school.sms.controller;

import com.school.sms.dto.student.StudentRequest;
import com.school.sms.dto.student.StudentResponse;

import com.school.sms.dto.teacher.TeacherRequest;
import com.school.sms.dto.teacher.TeacherResponse;

import com.school.sms.dto.parent.ParentRequest;
import com.school.sms.dto.parent.ParentResponse;

import com.school.sms.dto.classroom.ClassRoomRequest;
import com.school.sms.dto.classroom.ClassRoomResponse;
import com.school.sms.dto.classroom.ClassRoomAssignmentRequest;
import com.school.sms.dto.classroom.ClassTeacherAssignmentRequest;

import com.school.sms.dto.user.CreateUserRequest;
import com.school.sms.dto.user.CreateUserResponse;
import com.school.sms.dto.user.UserResponse;

import com.school.sms.dto.leave.LeaveResponse;

import com.school.sms.dto.report.ReportRequest;
import com.school.sms.dto.report.ReportResponse;

import com.school.sms.dto.attendance.AttendanceRequest;
import com.school.sms.dto.attendance.AttendanceResponse;

import com.school.sms.entity.User;

import com.school.sms.enums.AttendanceStatus;

import com.school.sms.security.CurrentUserService;

import com.school.sms.service.AdminService;
import com.school.sms.service.StudentService;
import com.school.sms.service.TeacherService;
import com.school.sms.service.ParentService;
import com.school.sms.service.ClassRoomService;
import com.school.sms.service.ClassRoomAssignmentService;
import com.school.sms.service.LeaveService;
import com.school.sms.service.ReportService;
import com.school.sms.service.AttendanceService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final ParentService parentService;
    private final ClassRoomService classRoomService;
    private final ClassRoomAssignmentService classRoomAssignmentService;
    private final LeaveService leaveService;
    private final ReportService reportService;
    private final CurrentUserService currentUserService;
    private final AttendanceService attendanceService;

    public AdminController(
            AdminService adminService,
            StudentService studentService,
            TeacherService teacherService,
            ParentService parentService,
            ClassRoomService classRoomService,
            ClassRoomAssignmentService classRoomAssignmentService,
            LeaveService leaveService,
            ReportService reportService,
            CurrentUserService currentUserService,
            AttendanceService attendanceService) {

        this.adminService = adminService;
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.parentService = parentService;
        this.classRoomService = classRoomService;
        this.classRoomAssignmentService = classRoomAssignmentService;
        this.leaveService = leaveService;
        this.reportService = reportService;
        this.currentUserService = currentUserService;
        this.attendanceService = attendanceService;
    }

    // ==================== DASHBOARD ====================

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Long>> getDashboardSummary() {

        return ResponseEntity.ok(adminService.getDashboardSummary());
    }

    // ==================== USER ACTIVATION ====================

    @PatchMapping("/users/{userId}/activate")
    public ResponseEntity<Void> activateUser(
            @PathVariable Long userId) {

        adminService.activateUser(userId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/users/{userId}/deactivate")
    public ResponseEntity<Void> deactivateUser(
            @PathVariable Long userId) {

        adminService.deactivateUser(userId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/parents/{parentId}/activate")
    public ResponseEntity<Void> activateParent(
            @PathVariable Long parentId) {

        parentService.activateParent(parentId);

        return ResponseEntity.noContent().build();
    }

    // ==================== STUDENT MANAGEMENT ====================

    @GetMapping("/students")
    public ResponseEntity<List<StudentResponse>> getAllStudents() {

        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/students/{studentId}")
    public ResponseEntity<StudentResponse> getStudentById(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                studentService.getStudentById(studentId));
    }

    @PutMapping("/students/{studentId}")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable Long studentId,
            @Valid @RequestBody StudentRequest request) {

        return ResponseEntity.ok(
                studentService.updateStudent(studentId, request));
    }

    @PatchMapping("/students/{studentId}/deactivate")
    public ResponseEntity<Void> deactivateStudent(
            @PathVariable Long studentId) {

        studentService.deactivateStudent(studentId);

        return ResponseEntity.noContent().build();
    }

    // ==================== TEACHER MANAGEMENT ====================

    @GetMapping("/teachers")
    public ResponseEntity<List<TeacherResponse>> getAllTeachers() {

        return ResponseEntity.ok(teacherService.getAllTeachers());
    }

    @GetMapping("/teachers/{teacherId}")
    public ResponseEntity<TeacherResponse> getTeacherById(
            @PathVariable Long teacherId) {

        return ResponseEntity.ok(
                teacherService.getTeacherById(teacherId));
    }

    @PutMapping("/teachers/{teacherId}")
    public ResponseEntity<TeacherResponse> updateTeacher(
            @PathVariable Long teacherId,
            @Valid @RequestBody TeacherRequest request) {

        return ResponseEntity.ok(
                teacherService.updateTeacher(teacherId, request));
    }

    @PatchMapping("/teachers/{teacherId}/deactivate")
    public ResponseEntity<Void> deactivateTeacher(
            @PathVariable Long teacherId) {

        teacherService.deactivateTeacher(teacherId);

        return ResponseEntity.noContent().build();
    }

    // ==================== PARENT MANAGEMENT ====================

    @GetMapping("/parents")
    public ResponseEntity<List<ParentResponse>> getAllParents() {

        return ResponseEntity.ok(parentService.getAllParents());
    }

    @GetMapping("/parents/{parentId}")
    public ResponseEntity<ParentResponse> getParentById(
            @PathVariable Long parentId) {

        return ResponseEntity.ok(
                parentService.getParentById(parentId));
    }

    @PutMapping("/parents/{parentId}")
    public ResponseEntity<ParentResponse> updateParent(
            @PathVariable Long parentId,
            @Valid @RequestBody ParentRequest request) {

        return ResponseEntity.ok(
                parentService.updateParent(parentId, request));
    }

    @PatchMapping("/parents/{parentId}/deactivate")
    public ResponseEntity<Void> deactivateParent(
            @PathVariable Long parentId) {

        parentService.deactivateParent(parentId);

        return ResponseEntity.noContent().build();
    }

    // ==================== CLASSROOM MANAGEMENT ====================

    @PostMapping("/classrooms")
    public ResponseEntity<ClassRoomResponse> createClassRoom(
            @Valid @RequestBody ClassRoomRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(classRoomService.createClassRoom(request));
    }

    @GetMapping("/classrooms")
    public ResponseEntity<List<ClassRoomResponse>> getAllClassRooms() {

        return ResponseEntity.ok(classRoomService.getAllClassRooms());
    }

    @GetMapping("/classrooms/{classRoomId}")
    public ResponseEntity<ClassRoomResponse> getClassRoomById(
            @PathVariable Long classRoomId) {

        return ResponseEntity.ok(
                classRoomService.getClassRoomById(classRoomId));
    }

    @PutMapping("/classrooms/{classRoomId}")
    public ResponseEntity<ClassRoomResponse> updateClassRoom(
            @PathVariable Long classRoomId,
            @Valid @RequestBody ClassRoomRequest request) {

        return ResponseEntity.ok(
                classRoomService.updateClassRoom(classRoomId, request));
    }

    @PatchMapping("/classrooms/{classRoomId}/deactivate")
    public ResponseEntity<Void> deactivateClassRoom(
            @PathVariable Long classRoomId) {

        classRoomService.deactivateClassRoom(classRoomId);

        return ResponseEntity.noContent().build();
    }

    // ==================== CLASSROOM-TEACHER ASSIGNMENT ====================

    @PostMapping("/classrooms/teachers/assign")
    public ResponseEntity<Void> assignTeacherToClassRoom(
            @Valid @RequestBody ClassRoomAssignmentRequest request) {

        classRoomAssignmentService.assignTeacherToClassRoom(request);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/classrooms/teachers/remove")
    public ResponseEntity<Void> removeTeacherFromClassRoom(
            @Valid @RequestBody ClassRoomAssignmentRequest request) {

        classRoomAssignmentService.removeTeacherFromClassRoom(request);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/classrooms/class-teacher")
    public ResponseEntity<Void> assignClassTeacher(
            @Valid @RequestBody ClassTeacherAssignmentRequest request) {

        classRoomAssignmentService.assignClassTeacher(request);

        return ResponseEntity.noContent().build();
    }

    // ==================== USER MANAGEMENT ====================

    @PostMapping("/users")
    public ResponseEntity<CreateUserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.createUser(request));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // ==================== REPORT MANAGEMENT ====================

    // Create Report
    @PostMapping("/reports")
    public ResponseEntity<ReportResponse> createReport(
            @Valid @RequestBody ReportRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.createReport(request));
    }

    // Get All Reports
    @GetMapping("/reports")
    public ResponseEntity<List<ReportResponse>> getAllReports() {

        return ResponseEntity.ok(reportService.getAllReports());
    }

    // Get Report By ID
    @GetMapping("/reports/{reportId}")
    public ResponseEntity<ReportResponse> getReportById(
            @PathVariable Long reportId) {

        return ResponseEntity.ok(
                reportService.getReportById(reportId));
    }

    // Update Report
    @PutMapping("/reports/{reportId}")
    public ResponseEntity<ReportResponse> updateReport(
            @PathVariable Long reportId,
            @Valid @RequestBody ReportRequest request) {

        return ResponseEntity.ok(
                reportService.updateReport(reportId, request));
    }

    // Delete Report (Soft Delete)
    @DeleteMapping("/reports/{reportId}")
    public ResponseEntity<Void> deleteReport(
            @PathVariable Long reportId) {

        reportService.deleteReport(reportId);

        return ResponseEntity.noContent().build();
    }

    // Get Reports By Student
    @GetMapping("/reports/student/{studentId}")
    public ResponseEntity<List<ReportResponse>> getReportsByStudent(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                reportService.getReportsByStudent(studentId));
    }

    // Get Reports By Academic Year
    @GetMapping("/reports/academic-year/{academicYear}")
    public ResponseEntity<List<ReportResponse>> getReportsByAcademicYear(
            @PathVariable String academicYear) {

        return ResponseEntity.ok(
                reportService.getReportsByAcademicYear(academicYear));
    }

    // ==================== ATTENDANCE MANAGEMENT ====================

    // Mark Attendance
    @PostMapping("/attendance")
    public ResponseEntity<AttendanceResponse> markAttendance(
            @Valid @RequestBody AttendanceRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attendanceService.markAttendance(request));
    }

    // Get All Attendance
    @GetMapping("/attendance")
    public ResponseEntity<List<AttendanceResponse>> getAllAttendance() {

        return ResponseEntity.ok(
                attendanceService.getAllAttendance());
    }

    // Get Attendance By ID
    @GetMapping("/attendance/{attendanceId}")
    public ResponseEntity<AttendanceResponse> getAttendanceById(
            @PathVariable Long attendanceId) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceById(attendanceId));
    }

    // Update Attendance
    @PutMapping("/attendance/{attendanceId}")
    public ResponseEntity<AttendanceResponse> updateAttendance(
            @PathVariable Long attendanceId,
            @Valid @RequestBody AttendanceRequest request) {

        return ResponseEntity.ok(
                attendanceService.updateAttendance(attendanceId, request));
    }

    // Delete Attendance
    @DeleteMapping("/attendance/{attendanceId}")
    public ResponseEntity<Void> deleteAttendance(
            @PathVariable Long attendanceId) {

        attendanceService.deleteAttendance(attendanceId);

        return ResponseEntity.noContent().build();
    }

    // Get Attendance By Student
    @GetMapping("/attendance/student/{studentId}")
    public ResponseEntity<List<AttendanceResponse>> getAttendanceByStudent(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceByStudent(studentId));
    }

    // Get Attendance By Date
    @GetMapping("/attendance/date/{date}")
    public ResponseEntity<List<AttendanceResponse>> getAttendanceByDate(
            @PathVariable LocalDate date) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceByDate(date));
    }

    // Get Attendance By Status
    @GetMapping("/attendance/status/{status}")
    public ResponseEntity<List<AttendanceResponse>> getAttendanceByStatus(
            @PathVariable AttendanceStatus status) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceByStatus(status));
    }

    // ==================== LEAVE MANAGEMENT ====================

    @GetMapping("/leaves")
    public ResponseEntity<List<LeaveResponse>> getAllLeaveRequests() {

        return ResponseEntity.ok(
                leaveService.getAllLeaveRequests());
    }

    @GetMapping("/leaves/{leaveRequestId}")
    public ResponseEntity<LeaveResponse> getLeaveRequestById(
            @PathVariable Long leaveRequestId) {

        return ResponseEntity.ok(
                leaveService.getLeaveRequestById(leaveRequestId));
    }

    @GetMapping("/leaves/pending")
    public ResponseEntity<List<LeaveResponse>> getPendingLeaveRequests() {

        return ResponseEntity.ok(
                leaveService.getPendingLeaveRequests());
    }

    @PatchMapping("/leaves/{leaveRequestId}/approve")
    public ResponseEntity<LeaveResponse> approveLeaveRequest(
            @PathVariable Long leaveRequestId) {

        User currentUser = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                leaveService.approveLeaveRequest(
                        leaveRequestId,
                        currentUser.getId()));
    }

    @PatchMapping("/leaves/{leaveRequestId}/reject")
    public ResponseEntity<LeaveResponse> rejectLeaveRequest(
            @PathVariable Long leaveRequestId,
            @RequestParam String rejectionReason) {

        User currentUser = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                leaveService.rejectLeaveRequest(
                        leaveRequestId,
                        currentUser.getId(),
                        rejectionReason));
    }
}
