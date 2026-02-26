package com.mpokket.mpokket.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRequest {

    @NotBlank
    private String userId;

    @NotBlank
    private String name;

    @Email
    private String email;

    private String phone;
}