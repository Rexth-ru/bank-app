package com.example.bank.service;

import com.example.bank.dao.AccountRepository;
import com.example.bank.entity.Account;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class BalanceScheduler {
    private final AccountRepository accounts;

    @Scheduled(fixedRate = 30000)
    @Transactional
    public void increaseBalances() {
        for (Long id : accounts.findAllAccountIds()) {
            accounts.findByIdForUpdate(id).ifPresent(Account::applyInterest);
        }
    }
}
