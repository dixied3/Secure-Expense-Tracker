package com.dixie.expense_tracker.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ExpenseResponse {

    private Long id ; 
    private String title ; 
    private String description ; 
    private BigDecimal amount ; 
    private LocalDate expenseDate;
    private Long categoryId;
    private String categoryName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;    
}
