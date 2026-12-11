package com.example.bank.service;

import com.example.bank.dto.AuthRequest;

public interface AuthService {
    String login(AuthRequest r);
}
