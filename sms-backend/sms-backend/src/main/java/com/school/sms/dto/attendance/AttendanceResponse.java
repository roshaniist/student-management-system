
package com.school.sms.dto.attendance;

import com.school.sms.enums.AttendanceStatus;

import java.time.LocalDate;

public class AttendanceResponse {

    private Long id;

    private Long studentId;

    private String studentName;

    private LocalDate attendanceDate;

    private AttendanceStatus status;

    private String remarks;

    public AttendanceResponse() {
    }

    public AttendanceResponse(Long id,
                              Long studentId,
                              String studentName,
                              LocalDate attendanceDate,
                              AttendanceStatus status,
                              String remarks) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.attendanceDate = attendanceDate;
        this.status = status;
        this.remarks = remarks;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
