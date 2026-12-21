
package com.school.sms.service;

import com.school.sms.dto.leave.LeaveRequestDto;
import com.school.sms.dto.leave.LeaveResponse;

import java.util.List;

public interface LeaveService {

    // Submit a new leave request
    LeaveResponse createLeaveRequest(LeaveRequestDto request);

    // Get all leave requests
    List<LeaveResponse> getAllLeaveRequests();

    // Get leave request by ID
    LeaveResponse getLeaveRequestById(Long leaveRequestId);

    // Get leave requests of a particular student
    List<LeaveResponse> getLeaveRequestsByStudent(Long studentId);

    // Get all pending leave requests
    List<LeaveResponse> getPendingLeaveRequests();

    // Approve a leave request
    LeaveResponse approveLeaveRequest(
            Long leaveRequestId,
            Long approverUserId
    );

    // Reject a leave request with a mandatory reason
    LeaveResponse rejectLeaveRequest(
            Long leaveRequestId,
            Long approverUserId,
            String rejectionReason
    );
}
