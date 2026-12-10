package com.dixie.expense_tracker.dto.response;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MonthlyExpenseSummaryResponse {

    private int year;

    private int month;

    private BigDecimal totalSpent;

    private long expenseCount;
}