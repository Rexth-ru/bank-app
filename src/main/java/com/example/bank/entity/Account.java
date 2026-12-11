package com.example.bank.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(name = "initial_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal initialBalance;

    public Account(User user, BigDecimal initial) {
        this.user = user;
        this.balance = initial;
        this.initialBalance = initial;
    }

    public void debit(BigDecimal amount) {
        balance = balance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public void applyInterest() {
        BigDecimal cap = initialBalance.multiply(new BigDecimal("2.07")).setScale(2, java.math.RoundingMode.DOWN);
        BigDecimal next = balance.multiply(new BigDecimal("1.10")).setScale(2, java.math.RoundingMode.DOWN);
        balance = next.min(cap);
    }
}
