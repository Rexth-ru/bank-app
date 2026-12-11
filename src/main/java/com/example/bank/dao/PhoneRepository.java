package com.example.bank.dao;

import com.example.bank.entity.PhoneData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PhoneRepository extends JpaRepository<PhoneData, Long> {
    List<PhoneData> findByUserId(Long userId);

    Optional<PhoneData> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    boolean existsByPhone(String phone);
}
