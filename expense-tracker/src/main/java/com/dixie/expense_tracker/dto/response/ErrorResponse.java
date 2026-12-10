package com.dixie.expense_tracker.dto.response;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ErrorResponse {

    private int status;

    private String message;

    private LocalDateTime timestamp;
}