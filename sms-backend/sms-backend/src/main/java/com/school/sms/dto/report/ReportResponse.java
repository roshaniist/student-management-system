
package com.school.sms.dto.report;

public class ReportResponse {

    private Long id;

    private String examName;

    private String academicYear;

    private Integer totalMarks;

    private Integer obtainedMarks;

    private String grade;

    private String remarks;

    private Long studentId;

    private String studentName;

    public ReportResponse() {
    }

    public ReportResponse(Long id,
                          String examName,
                          String academicYear,
                          Integer totalMarks,
                          Integer obtainedMarks,
                          String grade,
                          String remarks,
                          Long studentId,
                          String studentName) {
        this.id = id;
        this.examName = examName;
        this.academicYear = academicYear;
        this.totalMarks = totalMarks;
        this.obtainedMarks = obtainedMarks;
        this.grade = grade;
        this.remarks = remarks;
        this.studentId = studentId;
        this.studentName = studentName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
}
