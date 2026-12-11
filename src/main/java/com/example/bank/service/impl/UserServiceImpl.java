package com.example.bank.service.impl;

import com.example.bank.dao.EmailRepository;
import com.example.bank.dao.PhoneRepository;
import com.example.bank.dao.UserRepository;
import com.example.bank.dto.UserResponse;
import com.example.bank.entity.EmailData;
import com.example.bank.entity.PhoneData;
import com.example.bank.entity.User;
import com.example.bank.exception.ApiException;
import com.example.bank.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository users;

    private final EmailRepository emails;

    private final PhoneRepository phones;

    @Transactional(readOnly = true)
    @Cacheable(value = "userSearch", key = "#dob+'|'+#name+'|'+#email+'|'+#phone+'|'+#page+'|'+#size")
    public Page<UserResponse> search(
            LocalDate dob,
            String name,
            String email,
            String phone,
            int page,
            int size) {

        if (size < 1 || size > 100 || page < 0) {
            log.warn("Invalid user search pagination: page={}, size={}", page, size);
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid pagination");
        }

        Page<UserResponse> result = users.search(
                        dob,
                        name,
                        email,
                        phone,
                        PageRequest.of(page, size, Sort.by("id").ascending()))
                .map(u -> new UserResponse(
                        u,
                        emails.findByUserId(u.getId()),
                        phones.findByUserId(u.getId())
                ));

        log.debug("User search completed: page={}, size={}, totalElements={}",
                page, size, result.getTotalElements());

        return result;
    }

    @Transactional
    @CacheEvict(value = "userSearch", allEntries = true)
    public void addEmail(Long userId, String email) {
        var u = user(userId);

        if (emails.existsByEmail(email)) {
            log.warn("Email addition rejected: email is already used");
            throw conflict("Email already used");
        }

        emails.save(new EmailData(u, email));

        log.info("Email added for userId={}", userId);
    }

    @Transactional
    @CacheEvict(value = "userSearch", allEntries = true)
    public void addPhone(Long userId, String phone) {
        var u = user(userId);

        if (phones.existsByPhone(phone)) {
            log.warn("Phone addition rejected: phone is already used");
            throw conflict("Phone already used");
        }

        phones.save(new PhoneData(u, phone));

        log.info("Phone added for userId={}", userId);
    }

    @Transactional
    @CacheEvict(value = "userSearch", allEntries = true)
    public void changeEmail(Long userId, Long id, String value) {
        var e = emails.findByIdAndUserId(id, userId)
                .orElseThrow(() -> notFound("Email not found"));

        if (emails.existsByEmail(value)) {
            log.warn("Email change rejected: email is already used, userId={}", userId);
            throw conflict("Email already used");
        }

        e.changeEmail(value);

        log.info("Email changed: userId={}, emailId={}", userId, id);
    }

    @Transactional
    @CacheEvict(value = "userSearch", allEntries = true)
    public void deleteEmail(Long userId, Long id) {
        if (emails.countByUserId(userId) <= 1) {
            log.warn("Email deletion rejected: userId={} has only one email", userId);
            throw conflict("At least one email is required");
        }

        var e = emails.findByIdAndUserId(id, userId)
                .orElseThrow(() -> notFound("Email not found"));

        emails.delete(e);

        log.info("Email deleted: userId={}, emailId={}", userId, id);
    }

    @Transactional
    @CacheEvict(value = "userSearch", allEntries = true)
    public void changePhone(Long userId, Long id, String value) {
        var p = phones.findByIdAndUserId(id, userId)
                .orElseThrow(() -> notFound("Phone not found"));

        if (phones.existsByPhone(value)) {
            log.warn("Phone change rejected: phone is already used, userId={}", userId);
            throw conflict("Phone already used");
        }

        p.changePhone(value);

        log.info("Phone changed: userId={}, phoneId={}", userId, id);
    }

    @Transactional
    @CacheEvict(value = "userSearch", allEntries = true)
    public void deletePhone(Long userId, Long id) {
        if (phones.countByUserId(userId) <= 1) {
            log.warn("Phone deletion rejected: userId={} has only one phone", userId);
            throw conflict("At least one phone is required");
        }

        var p = phones.findByIdAndUserId(id, userId)
                .orElseThrow(() -> notFound("Phone not found"));

        phones.delete(p);

        log.info("Phone deleted: userId={}, phoneId={}", userId, id);
    }

    private User user(Long id) {
        return users.findById(id)
                .orElseThrow(() -> notFound("User not found"));
    }

    private ApiException notFound(String message) {
        log.warn("Resource not found: {}", message);
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }

    private ApiException conflict(String message) {
        log.warn("Operation rejected: {}", message);
        return new ApiException(HttpStatus.CONFLICT, message);
    }
}
