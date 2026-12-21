package com.school.sms.repository;

import com.school.sms.entity.Parent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface ParentRepository extends JpaRepository<Parent, Long> {

    Optional<Parent> findByUserId(Long userId);

    List<Parent> findByActiveTrue();

    // Check whether parent exists for a User ID
    boolean existsByUserId(Long userId);
}


