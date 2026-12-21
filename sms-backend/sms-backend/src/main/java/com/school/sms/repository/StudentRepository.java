
package com.school.sms.repository;

import com.school.sms.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByAdmissionNumber(String admissionNumber);

    boolean existsByAdmissionNumber(String admissionNumber);

    boolean existsByUserId(Long userId);

    Optional<Student> findByUserId(Long userId);

    // Find all students belonging to a parent
    List<Student> findByParentId(Long parentId);

    // Find all students belonging to a classroom
    List<Student> findByClassRoomId(Long classRoomId);

    List<Student> findByActiveTrue();

}
