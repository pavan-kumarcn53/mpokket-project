package com.mpokket.mpokket.exception;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ErrorResponse {

    private String message;
    private String requestId;
    private Instant timestamp;
}