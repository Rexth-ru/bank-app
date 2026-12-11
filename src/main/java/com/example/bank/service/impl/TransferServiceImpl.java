package com.example.bank.service.impl;

import com.example.bank.dao.AccountRepository;
import com.example.bank.exception.ApiException;
import com.example.bank.service.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;


@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final AccountRepository accounts;

    @Override
    @Transactional
    public void transfer(Long fromUserId, Long toUserId, BigDecimal amount) {

        if (fromUserId == null || toUserId == null) {
            throw bad("User ID cannot be null");
        }

        if (fromUserId.equals(toUserId)) {
            throw bad("Cannot transfer to yourself");
        }

        if (amount == null
                || amount.scale() > 2
                || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw bad("Amount must be positive with max 2 decimals");
        }

        Long firstId = Math.min(fromUserId, toUserId);
        Long secondId = Math.max(fromUserId, toUserId);

        var first = accounts.findByUserIdForUpdate(firstId)
                .orElseThrow(() -> missing("Account not found"));

        var second = accounts.findByUserIdForUpdate(secondId)
                .orElseThrow(() -> missing("Account not found"));

        var from = first.getUser().getId().equals(fromUserId)
                ? first : second;

        var to = first.getUser().getId().equals(toUserId)
                ? first : second;

        if (from.getBalance().compareTo(amount) < 0) {
            throw bad("Insufficient funds");
        }

        from.debit(amount);
        to.credit(amount);
    }

    private ApiException bad(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }

    private ApiException missing(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }
}
