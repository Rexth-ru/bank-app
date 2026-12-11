package com.example.bank.dto;

public class TokenResponse {
    private final String token;

    public TokenResponse(String t) {
        token = t;
    }

    public String getToken() {
        return token;
    }
}
