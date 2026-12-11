package com.example.bank.service;

import com.example.bank.dto.UserResponse;
import org.springframework.data.domain.Page;

import java.time.LocalDate;

public interface UserService {
    Page<UserResponse> search(LocalDate dob, String name, String email, String phone, int page, int size);

    void addEmail(Long userId, String email);

    void addPhone(Long userId, String phone);

    void changeEmail(Long userId, Long id, String value);

    void deleteEmail(Long userId, Long id);

    void changePhone(Long userId, Long id, String value);

    void deletePhone(Long userId, Long id);
}
