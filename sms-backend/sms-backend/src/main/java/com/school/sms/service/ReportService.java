
package com.school.sms.service;

import com.school.sms.dto.report.ReportRequest;
import com.school.sms.dto.report.ReportResponse;

import java.util.List;

public interface ReportService {

    // Create a student report
    ReportResponse createReport(ReportRequest request);

    // Get all reports
    List<ReportResponse> getAllReports();

    // Get report by ID
    ReportResponse getReportById(Long reportId);

    // Update report details
    ReportResponse updateReport(Long reportId, ReportRequest request);

    // Delete report
    void deleteReport(Long reportId);

    // Get all reports of a particular student
    List<ReportResponse> getReportsByStudent(Long studentId);

    // Get reports by academic year
    List<ReportResponse> getReportsByAcademicYear(String academicYear);
}
