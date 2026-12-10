package com.dixie.expense_tracker.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class ExpenseRequest {

    @NotBlank(message = "Title is required")
    @Size(
            min = 2,
            max = 100,
            message = "Title must contain between 2 and 100 characters"
    )
    private String title ; 

    @Size(
        max = 500,
        message = "Description cannot exceed 500 characters")
    private String description ; 

    @NotNull(message = "Amount is required")
    @DecimalMin(
            value = "0.01",
            message = "Amount must be greater than zero"
    )
    private BigDecimal amount ; 

    @NotNull(message = "Expense date is required")
    @PastOrPresent(message = "Expense date cannot be in the future")
    private LocalDate expenseDate ; 

    @NotNull(message = "Category ID is required")
    private Long categoryId ; 

    
}
