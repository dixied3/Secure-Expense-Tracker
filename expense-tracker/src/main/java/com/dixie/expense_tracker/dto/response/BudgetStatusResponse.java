package com.dixie.expense_tracker.dto.response;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Getter;

//this class represents the response for budget status, including the year, month, budget amount, spent amount, remaining amount, and whether the budget has been exceeded.
//it is different from BudgetResponse, which represents the budget entity itself, and from ExpenseSummaryResponse, which summarizes expenses without considering the budget.
//why do we need to create this class? because we want to provide a clear and concise response to the client about the budget status, which is not directly represented by any existing entity or summary class. this class allows us to encapsulate the relevant information in a single response object, making it easier for the client to understand the budget situation at a glance.
//can we also skip this class and just use BudgetResponse? technically yes, but it would not convey the same information. BudgetResponse only tells us about the budget itself, while BudgetStatusResponse tells us how much has been spent, how much is remaining, and whether the budget has been exceeded. this is crucial information for users who want to track their expenses against their budget.

@Getter
@Builder
public class BudgetStatusResponse {

    private int year;

    private int month;

    private BigDecimal budgetAmount;

    private BigDecimal spentAmount;

    private BigDecimal remainingAmount;

    private boolean exceeded;
}