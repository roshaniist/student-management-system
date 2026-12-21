
package com.school.sms.controller;

import com.school.sms.dto.student.StudentResponse;
import com.school.sms.dto.classroom.ClassRoomResponse;
import com.school.sms.dto.attendance.AttendanceResponse;
import com.school.sms.dto.report.ReportResponse;
import com.school.sms.dto.leave.LeaveRequestDto;
import com.school.sms.dto.leave.LeaveResponse;

import com.school.sms.entity.Student;

import com.school.sms.security.CurrentUserService;

import com.school.sms.service.StudentService;
import com.school.sms.service.ClassRoomService;
import com.school.sms.service.AttendanceService;
import com.school.sms.service.ReportService;
import com.school.sms.service.LeaveService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;
    private final ClassRoomService classRoomService;
    private final AttendanceService attendanceService;
    private final ReportService reportService;
    private final LeaveService leaveService;
    private final CurrentUserService currentUserService;

    public StudentController(
            StudentService studentService,
            ClassRoomService classRoomService,
            AttendanceService attendanceService,
            ReportService reportService,
            LeaveService leaveService,
            CurrentUserService currentUserService) {

        this.studentService = studentService;
        this.classRoomService = classRoomService;
        this.attendanceService = attendanceService;
        this.reportService = reportService;
        this.leaveService = leaveService;
        this.currentUserService = currentUserService;
    }

    // ==================== OWN PROFILE ====================

    @GetMapping("/me/profile")
    public ResponseEntity<StudentResponse> getMyProfile() {

        Student currentStudent =
                currentUserService.getCurrentStudent();

        return ResponseEntity.ok(
                studentService.getStudentById(currentStudent.getId()));
    }

    // ==================== OWN CLASSROOM ====================

    @GetMapping("/me/classroom")
    public ResponseEntity<ClassRoomResponse> getMyClassRoom() {

        Student currentStudent =
                currentUserService.getCurrentStudent();

        StudentResponse student =
                studentService.getStudentById(currentStudent.getId());

        return ResponseEntity.ok(
                classRoomService.getClassRoomById(
                        student.getClassRoomId()));
    }

    // ==================== OWN ATTENDANCE ====================

    @GetMapping("/me/attendance")
    public ResponseEntity<List<AttendanceResponse>> getMyAttendance() {

        Student currentStudent =
                currentUserService.getCurrentStudent();

        return ResponseEntity.ok(
                attendanceService.getAttendanceByStudent(
                        currentStudent.getId()));
    }

    // ==================== OWN REPORTS ====================

    @GetMapping("/me/reports")
    public ResponseEntity<List<ReportResponse>> getMyReports() {

        Student currentStudent =
                currentUserService.getCurrentStudent();

        return ResponseEntity.ok(
                reportService.getReportsByStudent(
                        currentStudent.getId()));
    }

    // ==================== CREATE OWN LEAVE REQUEST ====================

    @PostMapping("/leaves")
    public ResponseEntity<LeaveResponse> createLeaveRequest(
            @Valid @RequestBody LeaveRequestDto request) {

        Student currentStudent =
                currentUserService.getCurrentStudent();

        // Never trust studentId supplied by the client
        request.setStudentId(currentStudent.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(leaveService.createLeaveRequest(request));
    }

    // ==================== OWN LEAVE HISTORY ====================

    @GetMapping("/me/leaves")
    public ResponseEntity<List<LeaveResponse>> getMyLeaveRequests() {

        Student currentStudent =
                currentUserService.getCurrentStudent();

        return ResponseEntity.ok(
                leaveService.getLeaveRequestsByStudent(
                        currentStudent.getId()));
    }
}
