package com.school.sms.repository;

import com.school.sms.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    // Find teacher by employee number
    Optional<Teacher> findByEmployeeNumber(String employeeNumber);

    // Check duplicate employee number
    boolean existsByEmployeeNumber(String employeeNumber);

    // Find teacher using User ID
    Optional<Teacher> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    // Find all active teachers
    List<Teacher> findByActiveTrue();
}
