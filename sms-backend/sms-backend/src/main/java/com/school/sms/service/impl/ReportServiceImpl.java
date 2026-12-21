
package com.school.sms.service.impl;

import com.school.sms.dto.report.ReportRequest;
import com.school.sms.dto.report.ReportResponse;
import com.school.sms.entity.Parent;
import com.school.sms.entity.Report;
import com.school.sms.entity.Student;
import com.school.sms.entity.Teacher;
import com.school.sms.entity.User;
import com.school.sms.enums.Role;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.ParentRepository;
import com.school.sms.repository.ReportRepository;
import com.school.sms.repository.StudentRepository;
import com.school.sms.repository.TeacherRepository;
import com.school.sms.security.CurrentUserService;
import com.school.sms.service.ReportService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ParentRepository parentRepository;
    private final CurrentUserService currentUserService;

    public ReportServiceImpl(
            ReportRepository reportRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            ParentRepository parentRepository,
            CurrentUserService currentUserService) {

        this.reportRepository = reportRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.parentRepository = parentRepository;
        this.currentUserService = currentUserService;
    }

    // Create report - ADMIN or assigned TEACHER only
    @Override
    public ReportResponse createReport(ReportRequest request) {

        validateMarks(request);

        User currentUser = getCurrentActiveUser();
        Teacher teacher = getTeacherForManagement(currentUser);

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        if (!Boolean.TRUE.equals(student.getActive())) {
            throw new BadRequestException(
                    "Cannot create report for an inactive student");
        }

        validateManagementAccess(currentUser, teacher, student);

        Report report = new Report();

        report.setExamName(request.getExamName());
        report.setAcademicYear(request.getAcademicYear());
        report.setTotalMarks(request.getTotalMarks());
        report.setObtainedMarks(request.getObtainedMarks());
        report.setGrade(request.getGrade());
        report.setRemarks(request.getRemarks());
        report.setStudent(student);
        report.setActive(true);

        Report savedReport = reportRepository.save(report);

        return mapToResponse(savedReport);
    }

    // Get all active reports accessible to the current user
    @Override
    @Transactional(readOnly = true)
    public List<ReportResponse> getAllReports() {

        User currentUser = getCurrentActiveUser();
        Teacher teacher = getTeacherForReading(currentUser);
        Parent parent = getParentForReading(currentUser);

        return reportRepository.findByActiveTrue()
                .stream()
                .filter(report ->
                        hasStudentReadAccess(
                                currentUser,
                                teacher,
                                parent,
                                report.getStudent()))
                .map(this::mapToResponse)
                .toList();
    }

    // Get active report by ID
    @Override
    @Transactional(readOnly = true)
    public ReportResponse getReportById(Long reportId) {

        User currentUser = getCurrentActiveUser();
        Teacher teacher = getTeacherForReading(currentUser);
        Parent parent = getParentForReading(currentUser);

        Report report = getReportEntity(reportId);

        if (!hasStudentReadAccess(
                currentUser, teacher, parent, report.getStudent())) {
            throw new BadRequestException(
                    "You are not authorized to view this student's report");
        }

        return mapToResponse(report);
    }

    // Update report - ADMIN or assigned TEACHER only
    @Override
    public ReportResponse updateReport(
            Long reportId,
            ReportRequest request) {

        validateMarks(request);

        User currentUser = getCurrentActiveUser();
        Teacher teacher = getTeacherForManagement(currentUser);

        Report report = getReportEntity(reportId);

        // Check access to the existing student's report
        validateManagementAccess(
                currentUser, teacher, report.getStudent());

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        if (!Boolean.TRUE.equals(student.getActive())) {
            throw new BadRequestException(
                    "Cannot assign report to an inactive student");
        }

        // Check access to the new student as well
        validateManagementAccess(currentUser, teacher, student);

        report.setExamName(request.getExamName());
        report.setAcademicYear(request.getAcademicYear());
        report.setTotalMarks(request.getTotalMarks());
        report.setObtainedMarks(request.getObtainedMarks());
        report.setGrade(request.getGrade());
        report.setRemarks(request.getRemarks());
        report.setStudent(student);

        Report updatedReport = reportRepository.save(report);

        return mapToResponse(updatedReport);
    }

    // Soft delete report - ADMIN or assigned TEACHER only
    @Override
    public void deleteReport(Long reportId) {

        User currentUser = getCurrentActiveUser();
        Teacher teacher = getTeacherForManagement(currentUser);

        Report report = getReportEntity(reportId);

        validateManagementAccess(
                currentUser, teacher, report.getStudent());

        report.setActive(false);

        reportRepository.save(report);
    }

    // Get active reports by student
    @Override
    @Transactional(readOnly = true)
    public List<ReportResponse> getReportsByStudent(Long studentId) {

        User currentUser = getCurrentActiveUser();
        Teacher teacher = getTeacherForReading(currentUser);
        Parent parent = getParentForReading(currentUser);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        if (!hasStudentReadAccess(
                currentUser, teacher, parent, student)) {
            throw new BadRequestException(
                    "You are not authorized to view this student's reports");
        }

        return reportRepository.findByStudentIdAndActiveTrue(studentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get active reports by academic year
    @Override
    @Transactional(readOnly = true)
    public List<ReportResponse> getReportsByAcademicYear(
            String academicYear) {

        User currentUser = getCurrentActiveUser();
        Teacher teacher = getTeacherForReading(currentUser);
        Parent parent = getParentForReading(currentUser);

        return reportRepository.findByAcademicYearAndActiveTrue(academicYear)
                .stream()
                .filter(report ->
                        hasStudentReadAccess(
                                currentUser,
                                teacher,
                                parent,
                                report.getStudent()))
                .map(this::mapToResponse)
                .toList();
    }

    // Validate marks
    private void validateMarks(ReportRequest request) {

        if (request.getObtainedMarks() > request.getTotalMarks()) {
            throw new BadRequestException(
                    "Obtained marks cannot be greater than total marks");
        }
    }

    // Get current active authenticated user
    private User getCurrentActiveUser() {

        User currentUser = currentUserService.getCurrentUser();

        if (!Boolean.TRUE.equals(currentUser.getActive())) {
            throw new BadRequestException(
                    "Inactive users cannot access reports");
        }

        return currentUser;
    }

    // Get teacher profile for management operations
    private Teacher getTeacherForManagement(User currentUser) {

        if (currentUser.getRole() == Role.ADMIN) {
            return null;
        }

        if (currentUser.getRole() != Role.TEACHER) {
            throw new BadRequestException(
                    "Only ADMIN or TEACHER can manage student reports");
        }

        return getActiveTeacher(currentUser);
    }

    // Get teacher profile for read operations
    private Teacher getTeacherForReading(User currentUser) {

        if (currentUser.getRole() == Role.ADMIN
                || currentUser.getRole() == Role.STUDENT
                || currentUser.getRole() == Role.PARENT) {
            return null;
        }

        if (currentUser.getRole() != Role.TEACHER) {
            throw new BadRequestException(
                    "You are not authorized to view student reports");
        }

        return getActiveTeacher(currentUser);
    }

    // Get parent profile for read operations
    private Parent getParentForReading(User currentUser) {

        if (currentUser.getRole() != Role.PARENT) {
            return null;
        }

        Parent parent = parentRepository.findByUserId(currentUser.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parent profile not found"));

        if (!Boolean.TRUE.equals(parent.getActive())) {
            throw new BadRequestException(
                    "Inactive parents cannot access reports");
        }

        return parent;
    }

    // Find active teacher profile
    private Teacher getActiveTeacher(User currentUser) {

        Teacher teacher = teacherRepository.findByUserId(currentUser.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Teacher profile not found"));

        if (!Boolean.TRUE.equals(teacher.getActive())) {
            throw new BadRequestException(
                    "Inactive teachers cannot access reports");
        }

        return teacher;
    }

    // Check whether current user can read this student's reports
    private boolean hasStudentReadAccess(
            User currentUser,
            Teacher teacher,
            Parent parent,
            Student student) {

        // ADMIN can view all student reports
        if (currentUser.getRole() == Role.ADMIN) {
            return true;
        }

        // STUDENT can view only their own reports
        if (currentUser.getRole() == Role.STUDENT) {
            return student.getUser() != null
                    && student.getUser().getId().equals(currentUser.getId());
        }

        // PARENT can view only their own children's reports
        if (currentUser.getRole() == Role.PARENT) {
            return parent != null
                    && student.getParent() != null
                    && student.getParent().getId().equals(parent.getId());
        }

        // TEACHER can view reports of assigned classrooms
        return isAssignedTeacher(teacher, student);
    }

    // Validate management access - ADMIN or assigned TEACHER only
    private void validateManagementAccess(
            User currentUser,
            Teacher teacher,
            Student student) {

        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }

        if (!isAssignedTeacher(teacher, student)) {
            throw new BadRequestException(
                    "You are not authorized to manage reports "
                            + "for this student's classroom");
        }
    }

    // Check whether teacher is assigned to student's classroom
    private boolean isAssignedTeacher(
            Teacher teacher,
            Student student) {

        if (teacher == null
                || student.getClassRoom() == null
                || teacher.getClassRooms() == null) {
            return false;
        }

        Long studentClassRoomId = student.getClassRoom().getId();

        return teacher.getClassRooms()
                .stream()
                .anyMatch(classRoom ->
                        classRoom.getId().equals(studentClassRoomId));
    }

    // Find active report by ID
    private Report getReportEntity(Long reportId) {

        Report report = reportRepository.findById(reportId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Report not found with ID: " + reportId));

        if (!Boolean.TRUE.equals(report.getActive())) {
            throw new ResourceNotFoundException(
                    "Report not found with ID: " + reportId);
        }

        return report;
    }

    // Convert Report entity into ReportResponse DTO
    private ReportResponse mapToResponse(Report report) {

        ReportResponse response = new ReportResponse();

        response.setId(report.getId());
        response.setExamName(report.getExamName());
        response.setAcademicYear(report.getAcademicYear());
        response.setTotalMarks(report.getTotalMarks());
        response.setObtainedMarks(report.getObtainedMarks());
        response.setGrade(report.getGrade());
        response.setRemarks(report.getRemarks());

        response.setStudentId(report.getStudent().getId());
        response.setStudentName(
                report.getStudent().getUser().getFullName());

        return response;
    }
}
