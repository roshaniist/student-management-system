
package com.school.sms.repository;

import com.school.sms.entity.ClassRoom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassRoomRepository extends JpaRepository<ClassRoom, Long> {

    Optional<ClassRoom> findByClassNameAndSectionAndAcademicYear(
            String className,
            String section,
            String academicYear
    );

    boolean existsByClassNameAndSectionAndAcademicYear(
            String className,
            String section,
            String academicYear
    );

    List<ClassRoom> findByAcademicYear(String academicYear);

    List<ClassRoom> findByActiveTrue();

    // Find an active classroom by ID
    Optional<ClassRoom> findByIdAndActiveTrue(Long id);

    // Find active classrooms where the teacher is the class teacher
    List<ClassRoom> findByClassTeacherIdAndActiveTrue(Long teacherId);

    // Check whether a teacher is the designated class teacher
    boolean existsByIdAndClassTeacherIdAndActiveTrue(
            Long classRoomId,
            Long teacherId
    );

    // Find active classrooms assigned to a teacher
    List<ClassRoom> findByTeachers_IdAndActiveTrue(Long teacherId);
}
