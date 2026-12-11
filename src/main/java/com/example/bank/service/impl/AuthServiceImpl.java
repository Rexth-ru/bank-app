package com.example.bank.service.impl;

import com.example.bank.dao.EmailRepository;
import com.example.bank.dao.UserRepository;
import com.example.bank.dto.AuthRequest;
import com.example.bank.exception.ApiException;
import com.example.bank.security.JwtService;
import com.example.bank.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final EmailRepository emails;

    private final UserRepository users;

    private final PasswordEncoder encoder;

    private final JwtService jwt;

    @Transactional(readOnly = true)
    public String login(AuthRequest r) {
        var email = emails.findAll().stream()
                .filter(x -> x.getEmail().equalsIgnoreCase(r.getEmail()))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        var user = users.findById(email.getUser().getId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!encoder.matches(r.getPassword(), user.getPasswordHash()))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        return jwt.generate(user.getId());
    }
}
