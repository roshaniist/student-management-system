
package com.school.sms.dto.student;

import java.time.LocalDate;

public class StudentResponse {

    private Long id;
    private String admissionNumber;
    private String studentName;
    private LocalDate dateOfBirth;
    private String parentName;

    private Long userId;
    private Long parentId;
    private Long classRoomId;

    private String className;
    private String section;
    private String academicYear;
    private Boolean active;

    // Default constructor
    public StudentResponse() {
    }

    // Parameterized constructor
    public StudentResponse(Long id,
                           String admissionNumber,
                           String studentName,
                           LocalDate dateOfBirth,
                           String parentName,
                           Long userId,
                           Long parentId,
                           Long classRoomId,
                           String className,
                           String section,
                           String academicYear,
                           Boolean active) {

        this.id = id;
        this.admissionNumber = admissionNumber;
        this.studentName = studentName;
        this.dateOfBirth = dateOfBirth;
        this.parentName = parentName;
        this.userId = userId;
        this.parentId = parentId;
        this.classRoomId = classRoomId;
        this.className = className;
        this.section = section;
        this.academicYear = academicYear;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAdmissionNumber() {
        return admissionNumber;
    }

    public void setAdmissionNumber(String admissionNumber) {
        this.admissionNumber = admissionNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Long getClassRoomId() {
        return classRoomId;
    }

    public void setClassRoomId(Long classRoomId) {
        this.classRoomId = classRoomId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
