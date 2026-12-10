package com.dixie.expense_tracker.repository.projection;


import java.math.BigDecimal;

public interface ExpenseSummaryProjection {

    BigDecimal getTotalSpent();

    Long getExpenseCount();
}