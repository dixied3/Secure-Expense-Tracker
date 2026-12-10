package com.dixie.expense_tracker.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BudgetRequest {

    @NotNull(message = "Budget amount is required")
    @DecimalMin(
        value = "0.01",
        message = "Budget amount must be greater than zero"
    )
    private BigDecimal amount;

    @Min(value = 2000, message = "Invalid year")
    private int year;

    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    private int month;
}