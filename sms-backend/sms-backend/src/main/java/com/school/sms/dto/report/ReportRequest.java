
package com.school.sms.dto.report;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReportRequest {

    @NotBlank(message = "Exam name is required")
    @Size(max = 100, message = "Exam name cannot exceed 100 characters")
    private String examName;

    @NotBlank(message = "Academic year is required")
    @Size(max = 20, message = "Academic year cannot exceed 20 characters")
    private String academicYear;

    @NotNull(message = "Total marks are required")
    @Min(value = 1, message = "Total marks must be at least 1")
    private Integer totalMarks;

    @NotNull(message = "Obtained marks are required")
    @Min(value = 0, message = "Obtained marks cannot be negative")
    private Integer obtainedMarks;

    @Size(max = 5, message = "Grade cannot exceed 5 characters")
    private String grade;

    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String remarks;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    public ReportRequest() {
    }

    public ReportRequest(String examName,
                         String academicYear,
                         Integer totalMarks,
                         Integer obtainedMarks,
                         String grade,
                         String remarks,
                         Long studentId) {
        this.examName = examName;
        this.academicYear = academicYear;
        this.totalMarks = totalMarks;
        this.obtainedMarks = obtainedMarks;
        this.grade = grade;
        this.remarks = remarks;
        this.studentId = studentId;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public Integer getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
    }

    public Integer getObtainedMarks() {
        return obtainedMarks;
    }

    public void setObtainedMarks(Integer obtainedMarks) {
        this.obtainedMarks = obtainedMarks;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
}
