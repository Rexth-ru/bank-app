package com.example.bank.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Objects;


@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "phone_data", uniqueConstraints = @UniqueConstraint(name = "uk_phone_data_phone", columnNames = "phone"))
public class PhoneData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 13)
    private String phone;

    public PhoneData(User user, String phone) {
        this.user = Objects.requireNonNull(user);
        changePhone(phone);
    }

    public void changePhone(String phone) {
        if (phone == null || !phone.matches("^7\\d{10,11}$")) {
            throw new IllegalArgumentException("Invalid phone number");
        }
        this.phone = phone;
    }
}