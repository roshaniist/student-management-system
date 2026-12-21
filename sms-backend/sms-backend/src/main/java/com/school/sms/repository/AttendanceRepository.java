
package com.school.sms.repository;

import com.school.sms.entity.Attendance;
import com.school.sms.enums.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // Find active attendance records of a student
    List<Attendance> findByStudentIdAndActiveTrue(Long studentId);

    // Find active attendance records for a particular date
    List<Attendance> findByAttendanceDateAndActiveTrue(
            LocalDate attendanceDate);

    // Find active attendance records by status
    List<Attendance> findByStatusAndActiveTrue(AttendanceStatus status);

    // Find active attendance records for a student on a particular date
    Optional<Attendance> findByStudentIdAndAttendanceDateAndActiveTrue(
            Long studentId,
            LocalDate attendanceDate
    );

    // Find all active attendance records
    List<Attendance> findByActiveTrue();

    // Check whether attendance exists, including inactive records
    boolean existsByStudentIdAndAttendanceDate(
            Long studentId,
            LocalDate attendanceDate
    );

    // Existing methods retained for compatibility
    List<Attendance> findByStudentId(Long studentId);

    List<Attendance> findByAttendanceDate(LocalDate attendanceDate);

    List<Attendance> findByStatus(AttendanceStatus status);

    Optional<Attendance> findByStudentIdAndAttendanceDate(
            Long studentId,
            LocalDate attendanceDate
    );
}
