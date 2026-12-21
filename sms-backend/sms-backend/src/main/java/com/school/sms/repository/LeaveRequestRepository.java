package com.school.sms.repository;

import com.school.sms.entity.LeaveRequest;
import com.school.sms.enums.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequest, Long> {

    // Find all leave requests of a student
    List<LeaveRequest> findByStudentId(Long studentId);

    // Find leave requests by status
    List<LeaveRequest> findByStatus(LeaveStatus status);

    // Find all pending leave requests
    List<LeaveRequest> findByStatusOrderByStartDateAsc(
            LeaveStatus status
    );

    // Find leave requests reviewed by a particular user
    List<LeaveRequest> findByApprovedById(Long userId);

    // Find leave requests of a student by status
    List<LeaveRequest> findByStudentIdAndStatus(
            Long studentId,
            LeaveStatus status
    );
}
