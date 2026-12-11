package com.example.bank.dto;

import lombok.Getter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Getter
public class PhoneRequest {
    @NotBlank
    @Pattern(regexp = "^7[0-9]{10,11}$")
    private String phone;

}
