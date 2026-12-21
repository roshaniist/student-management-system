
package com.school.sms.service;

import com.school.sms.dto.attendance.AttendanceRequest;
import com.school.sms.dto.attendance.AttendanceResponse;
import com.school.sms.enums.AttendanceStatus;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

    // Mark attendance for a student
    AttendanceResponse markAttendance(AttendanceRequest request);

    // Get all attendance records
    List<AttendanceResponse> getAllAttendance();

    // Get attendance by ID
    AttendanceResponse getAttendanceById(Long attendanceId);

    // Update attendance
    AttendanceResponse updateAttendance(
            Long attendanceId,
            AttendanceRequest request
    );

    // Delete attendance
    void deleteAttendance(Long attendanceId);

    // Get attendance records of a student
    List<AttendanceResponse> getAttendanceByStudent(Long studentId);

    // Get attendance records for a particular date
    List<AttendanceResponse> getAttendanceByDate(LocalDate date);

    // Get attendance records by status
    List<AttendanceResponse> getAttendanceByStatus(AttendanceStatus status);
}
