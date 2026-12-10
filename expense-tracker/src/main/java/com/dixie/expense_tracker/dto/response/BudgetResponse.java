package com.dixie.expense_tracker.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BudgetResponse {

    private Long id;

    private BigDecimal amount;

    private int year;

    private int month;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}