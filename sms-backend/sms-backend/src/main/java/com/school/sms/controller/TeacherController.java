
package com.school.sms.controller;

import com.school.sms.dto.attendance.AttendanceRequest;
import com.school.sms.dto.attendance.AttendanceResponse;

import com.school.sms.dto.report.ReportRequest;
import com.school.sms.dto.report.ReportResponse;

import com.school.sms.dto.student.StudentResponse;
import com.school.sms.service.StudentService;

import com.school.sms.dto.leave.LeaveResponse;
import com.school.sms.dto.classroom.ClassRoomResponse;
import com.school.sms.dto.teacher.TeacherResponse;

import com.school.sms.entity.User;

import com.school.sms.security.CurrentUserService;

import com.school.sms.service.AttendanceService;
import com.school.sms.service.ReportService;
import com.school.sms.service.LeaveService;
import com.school.sms.service.ClassRoomService;
import com.school.sms.service.TeacherService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private final AttendanceService attendanceService;
    private final ReportService reportService;
    private final LeaveService leaveService;
    private final CurrentUserService currentUserService;
    private final ClassRoomService classRoomService;
    private final TeacherService teacherService;
    private final StudentService studentService;

    public TeacherController(
            AttendanceService attendanceService,
            ReportService reportService,
            LeaveService leaveService,
            CurrentUserService currentUserService,
            ClassRoomService classRoomService,
            TeacherService teacherService, StudentService studentService) {

        this.attendanceService = attendanceService;
        this.reportService = reportService;
        this.leaveService = leaveService;
        this.currentUserService = currentUserService;
        this.classRoomService = classRoomService;
        this.teacherService = teacherService;
        this.studentService = studentService;
    }

    // ==================== MY PROFILE ====================

    @GetMapping("/me/profile")
    public ResponseEntity<TeacherResponse> getMyProfile() {

        User currentUser = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                teacherService.getMyProfile(currentUser.getId())
        );
    }


    // ==================== STUDENT MANAGEMENT ====================

    @GetMapping("/classrooms/{classRoomId}/students")
    public ResponseEntity<List<StudentResponse>> getStudentsByClassRoom(
            @PathVariable Long classRoomId) {

        Long teacherId = currentUserService.getCurrentTeacher().getId();

        return ResponseEntity.ok(
                studentService.getStudentsByTeacherAndClassRoom(
                        teacherId,
                        classRoomId
                )
        );
    }

    // ==================== MY ASSIGNED CLASSROOMS ====================

    @GetMapping("/me/classrooms")
    public ResponseEntity<List<ClassRoomResponse>> getMyClassRooms() {

        Long teacherId = currentUserService.getCurrentTeacher().getId();

        return ResponseEntity.ok(
                classRoomService.getClassRoomsByTeacher(teacherId)
        );
    }

    // ==================== ATTENDANCE MANAGEMENT ====================

    @PostMapping("/attendance")
    public ResponseEntity<AttendanceResponse> markAttendance(
            @Valid @RequestBody AttendanceRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attendanceService.markAttendance(request));
    }

    @GetMapping("/attendance")
    public ResponseEntity<List<AttendanceResponse>> getAllAttendance() {

        return ResponseEntity.ok(
                attendanceService.getAllAttendance());
    }

    @GetMapping("/attendance/{attendanceId}")
    public ResponseEntity<AttendanceResponse> getAttendanceById(
            @PathVariable Long attendanceId) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceById(attendanceId));
    }

    @PutMapping("/attendance/{attendanceId}")
    public ResponseEntity<AttendanceResponse> updateAttendance(
            @PathVariable Long attendanceId,
            @Valid @RequestBody AttendanceRequest request) {

        return ResponseEntity.ok(
                attendanceService.updateAttendance(attendanceId, request));
    }

    @DeleteMapping("/attendance/{attendanceId}")
    public ResponseEntity<Void> deleteAttendance(
            @PathVariable Long attendanceId) {

        attendanceService.deleteAttendance(attendanceId);

        return ResponseEntity.noContent().build();
    }

    // ==================== REPORT MANAGEMENT ====================

    @PostMapping("/reports")
    public ResponseEntity<ReportResponse> createReport(
            @Valid @RequestBody ReportRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.createReport(request));
    }

    @GetMapping("/reports")
    public ResponseEntity<List<ReportResponse>> getAllReports() {

        return ResponseEntity.ok(reportService.getAllReports());
    }

    @GetMapping("/reports/{reportId}")
    public ResponseEntity<ReportResponse> getReportById(
            @PathVariable Long reportId) {

        return ResponseEntity.ok(
                reportService.getReportById(reportId));
    }

    @PutMapping("/reports/{reportId}")
    public ResponseEntity<ReportResponse> updateReport(
            @PathVariable Long reportId,
            @Valid @RequestBody ReportRequest request) {

        return ResponseEntity.ok(
                reportService.updateReport(reportId, request));
    }

    @DeleteMapping("/reports/{reportId}")
    public ResponseEntity<Void> deleteReport(
            @PathVariable Long reportId) {

        reportService.deleteReport(reportId);

        return ResponseEntity.noContent().build();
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

    // ==================== APPROVE LEAVE ====================

    @PatchMapping("/leaves/{leaveRequestId}/approve")
    public ResponseEntity<LeaveResponse> approveLeaveRequest(
            @PathVariable Long leaveRequestId) {

        User currentUser = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                leaveService.approveLeaveRequest(
                        leaveRequestId,
                        currentUser.getId()));
    }

    // ==================== REJECT LEAVE ====================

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
