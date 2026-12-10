package com.dixie.expense_tracker.service;

import com.dixie.expense_tracker.dto.request.BudgetRequest;
import com.dixie.expense_tracker.dto.response.BudgetResponse;
import com.dixie.expense_tracker.dto.response.BudgetStatusResponse;

public interface BudgetService {

    BudgetResponse createBudget(
            BudgetRequest request
    );

    BudgetResponse getBudget(
            int year,
            int month
    );

    BudgetStatusResponse getBudgetStatus(
            int year,
            int month
    );
}