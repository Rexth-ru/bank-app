package com.example.bank.dto;

import lombok.Getter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
public class ContactRequest {
    @NotBlank
    @Email
    @Size(max = 200)
    private String email;

}
