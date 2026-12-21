
package com.school.sms.controller;

import com.school.sms.dto.parent.ParentResponse;
import com.school.sms.dto.report.ReportResponse;
import com.school.sms.dto.student.StudentResponse;

import com.school.sms.entity.Parent;

import com.school.sms.exception.UnauthorizedException;

import com.school.sms.security.CurrentUserService;

import com.school.sms.service.ParentService;
import com.school.sms.service.ReportService;
import com.school.sms.service.StudentService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parent")
public class ParentController {

    private final ParentService parentService;
    private final ReportService reportService;
    private final StudentService studentService;
    private final CurrentUserService currentUserService;

    public ParentController(
            ParentService parentService,
            ReportService reportService,
            StudentService studentService,
            CurrentUserService currentUserService) {

        this.parentService = parentService;
        this.reportService = reportService;
        this.studentService = studentService;
        this.currentUserService = currentUserService;
    }

    // ==================== OWN PARENT PROFILE ====================

    @GetMapping("/me/profile")
    public ResponseEntity<ParentResponse> getMyProfile() {

        Parent currentParent =
                currentUserService.getCurrentParent();

        return ResponseEntity.ok(
                parentService.getParentById(currentParent.getId()));
    }

    // ==================== OWN CHILDREN LIST ====================

    @GetMapping("/me/children")
    public ResponseEntity<List<StudentResponse>> getMyChildren() {

        Parent currentParent =
                currentUserService.getCurrentParent();

        List<StudentResponse> children =
                studentService.getStudentsByParent(
                        currentParent.getId());

        return ResponseEntity.ok(children);
    }

    // ==================== OWN CHILD PROFILE ====================

    @GetMapping("/me/children/{studentId}/profile")
    public ResponseEntity<StudentResponse> getChildProfile(
            @PathVariable Long studentId) {

        Parent currentParent =
                currentUserService.getCurrentParent();

        boolean isOwnChild =
                studentService.isStudentLinkedToParent(
                        studentId,
                        currentParent.getId());

        if (!isOwnChild) {
            throw new UnauthorizedException(
                    "You are not authorized to access this student's profile");
        }

        return ResponseEntity.ok(
                studentService.getStudentById(studentId));
    }

    // ==================== OWN CHILD REPORTS ====================

    @GetMapping("/me/children/{studentId}/reports")
    public ResponseEntity<List<ReportResponse>> getChildReports(
            @PathVariable Long studentId) {

        Parent currentParent =
                currentUserService.getCurrentParent();

        boolean isOwnChild =
                studentService.isStudentLinkedToParent(
                        studentId,
                        currentParent.getId());

        if (!isOwnChild) {
            throw new UnauthorizedException(
                    "You are not authorized to access this student's reports");
        }

        return ResponseEntity.ok(
                reportService.getReportsByStudent(studentId));
    }
}
