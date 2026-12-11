package com.example.bank.controller;

import com.example.bank.dto.ContactRequest;
import com.example.bank.dto.PhoneRequest;
import com.example.bank.dto.UserResponse;
import com.example.bank.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    private Long me(Authentication authentication) {
        return ((Number) authentication.getPrincipal()).longValue();
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public Page<UserResponse> search(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateOfBirth,

            @RequestParam(required = false)
            String name,

            @RequestParam(required = false)
            String email,

            @RequestParam(required = false)
            String phone,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size) {

        return service.search(dateOfBirth, name, email, phone, page, size);
    }

    @PostMapping("/me/emails")
    @PreAuthorize("hasRole('USER')")
    public void addEmail(
            Authentication authentication,
            @Valid @RequestBody ContactRequest request) {

        service.addEmail(me(authentication), request.getEmail());
    }

    @PutMapping("/me/emails/{id}")
    @PreAuthorize("hasRole('USER')")
    public void changeEmail(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ContactRequest request) {

        service.changeEmail(me(authentication), id, request.getEmail());
    }

    @DeleteMapping("/me/emails/{id}")
    @PreAuthorize("hasRole('USER')")
    public void deleteEmail(
            Authentication authentication,
            @PathVariable Long id) {

        service.deleteEmail(me(authentication), id);
    }

    @PostMapping("/me/phones")
    @PreAuthorize("hasRole('USER')")
    public void addPhone(
            Authentication authentication,
            @Valid @RequestBody PhoneRequest request) {

        service.addPhone(me(authentication), request.getPhone());
    }

    @PutMapping("/me/phones/{id}")
    @PreAuthorize("hasRole('USER')")
    public void changePhone(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody PhoneRequest request) {

        service.changePhone(me(authentication), id, request.getPhone());
    }

    @DeleteMapping("/me/phones/{id}")
    @PreAuthorize("hasRole('USER')")
    public void deletePhone(
            Authentication authentication,
            @PathVariable Long id) {

        service.deletePhone(me(authentication), id);
    }
}
