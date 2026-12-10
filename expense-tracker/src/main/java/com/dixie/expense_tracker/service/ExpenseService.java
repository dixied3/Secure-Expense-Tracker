package com.dixie.expense_tracker.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.dixie.expense_tracker.dto.request.ExpenseRequest;
import com.dixie.expense_tracker.dto.response.CategoryExpenseSummaryResponse;
import com.dixie.expense_tracker.dto.response.ExpenseResponse;
import com.dixie.expense_tracker.dto.response.ExpenseSummaryResponse;
import com.dixie.expense_tracker.dto.response.MonthlyExpenseSummaryResponse;

public interface ExpenseService {

    //response dto class(data type) used
    ExpenseResponse createExpense(ExpenseRequest request) ; 

    // Page<ExpenseResponse> getAllExpenses(int page,int size);

    // Page<ExpenseResponse> getAllExpenses(
    //     int page,
    //     int size,
    //     String sortBy,
    //     String direction
    // );

      //this method will return a page of expenses for a specific user and category, based on the provided userId, categoryId, and pagination information.
    Page<ExpenseResponse> getAllExpenses(
        int page,
        int size,
        String sortBy,
        String direction
       
);
    
    
 
    ExpenseResponse getExpenseById(Long id) ; 

    ExpenseResponse updateExpense(Long expenseId , ExpenseRequest request) ; 

    void deleteExpense(Long expenseId) ; 

    ExpenseSummaryResponse getExpenseSummary();
    
    MonthlyExpenseSummaryResponse getMonthlyExpenseSummary(int year,int month);

    List<CategoryExpenseSummaryResponse> getMonthlyCategorySummary(int year, int month );
    

}
