package com.example.bank.dao;

import com.example.bank.entity.EmailData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmailRepository extends JpaRepository<EmailData, Long> {

    List<EmailData> findByUserId(Long userId);

    Optional<EmailData> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    boolean existsByEmail(String email);
}
