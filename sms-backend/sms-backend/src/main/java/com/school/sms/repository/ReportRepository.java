
package com.school.sms.repository;

import com.school.sms.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    // Find all active reports belonging to a student
    List<Report> findByStudentIdAndActiveTrue(Long studentId);

    // Find active reports by examination name
    List<Report> findByExamNameAndActiveTrue(String examName);

    // Find active reports by academic year
    List<Report> findByAcademicYearAndActiveTrue(String academicYear);

    // Find active reports of a student for a particular academic year
    List<Report> findByStudentIdAndAcademicYearAndActiveTrue(
            Long studentId,
            String academicYear
    );

    // Find all active reports
    List<Report> findByActiveTrue();

    // Existing methods retained for compatibility
    List<Report> findByStudentId(Long studentId);

    List<Report> findByExamName(String examName);

    List<Report> findByAcademicYear(String academicYear);

    List<Report> findByStudentIdAndAcademicYear(
            Long studentId,
            String academicYear
    );
}
