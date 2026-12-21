
package com.school.sms.dto.leave;

import com.school.sms.enums.LeaveStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class LeaveResponse {

    private Long id;

    private String leaveType;

    private String reason;

    private LocalDate startDate;

    private LocalDate endDate;

    private LeaveStatus status;

    private String rejectionReason;

    private Long studentId;

    private String studentName;

    private String approvedByName;

    private LocalDateTime actionDate;

    public LeaveResponse() {
    }

    public LeaveResponse(Long id,
                         String leaveType,
                         String reason,
                         LocalDate startDate,
                         LocalDate endDate,
                         LeaveStatus status,
                         String rejectionReason,
                         Long studentId,
                         String studentName,
                         String approvedByName,
                         LocalDateTime actionDate) {

        this.id = id;
        this.leaveType = leaveType;
        this.reason = reason;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.rejectionReason = rejectionReason;
        this.studentId = studentId;
        this.studentName = studentName;
        this.approvedByName = approvedByName;
        this.actionDate = actionDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(String leaveType) {
        this.leaveType = leaveType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LeaveStatus getStatus() {
        return status;
    }

    public void setStatus(LeaveStatus status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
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

    public String getApprovedByName() {
        return approvedByName;
    }

    public void setApprovedByName(String approvedByName) {
        this.approvedByName = approvedByName;
    }

    public LocalDateTime getActionDate() {
        return actionDate;
    }

    public void setActionDate(LocalDateTime actionDate) {
        this.actionDate = actionDate;
    }
}
