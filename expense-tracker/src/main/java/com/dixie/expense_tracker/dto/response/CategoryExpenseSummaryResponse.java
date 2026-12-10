package com.dixie.expense_tracker.dto.response;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CategoryExpenseSummaryResponse {

    private Long categoryId;

    private String categoryName;

    private BigDecimal totalSpent;

    private long expenseCount;
}