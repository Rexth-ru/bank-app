package com.example.bank.dto;

import com.example.bank.entity.EmailData;
import com.example.bank.entity.PhoneData;
import com.example.bank.entity.User;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public class UserResponse {
    private final Long id;

    private final String name;

    private final LocalDate dateOfBirth;

    private final List<String> emails;

    private final List<String> phones;

    public UserResponse(User u, List<EmailData> es, List<PhoneData> ps) {
        id = u.getId();
        name = u.getName();
        dateOfBirth = u.getDateOfBirth();
        emails = es.stream().map(EmailData::getEmail).collect(Collectors.toList());
        phones = ps.stream().map(PhoneData::getPhone).collect(Collectors.toList());
    }

}
