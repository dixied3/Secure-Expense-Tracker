package com.dixie.expense_tracker.dto.response;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ExpenseSummaryResponse {

    private BigDecimal totalSpent;

    private long expenseCount;
}
