package com.mpokket.mpokket.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class UserResponse {
    private String userId;
    private String name;
    private String email;
    private String phone;
    private Instant createdAt;
}
