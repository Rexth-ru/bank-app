package com.example.bank.service;

import com.example.bank.dao.AccountRepository;
import com.example.bank.exception.ApiException;
import com.example.bank.service.impl.TransferServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {
    @Mock
    AccountRepository accounts;

    @InjectMocks
    TransferServiceImpl service;

    @Test
    void rejectsTransferToSelf() {
        ApiException ex = assertThrows(ApiException.class, () -> service.transfer(1L, 1L, new BigDecimal("10.00")));
        assertEquals("Cannot transfer to yourself", ex.getMessage());
        verifyNoInteractions(accounts);
    }

    @Test
    void rejectsZeroOrNegativeAmount() {
        assertThrows(ApiException.class, () -> service.transfer(1L, 2L, new BigDecimal("0.00")));
        assertThrows(ApiException.class, () -> service.transfer(1L, 2L, new BigDecimal("-1.00")));
        verifyNoInteractions(accounts);
    }

    @Test
    void rejectsMoreThanTwoDecimalPlaces() {
        assertThrows(ApiException.class, () -> service.transfer(1L, 2L, new BigDecimal("1.001")));
        verifyNoInteractions(accounts);
    }
}
