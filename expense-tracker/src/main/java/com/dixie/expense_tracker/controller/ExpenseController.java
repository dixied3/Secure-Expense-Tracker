package com.dixie.expense_tracker.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dixie.expense_tracker.dto.request.ExpenseRequest;
import com.dixie.expense_tracker.dto.response.CategoryExpenseSummaryResponse;
import com.dixie.expense_tracker.dto.response.ExpenseResponse;
import com.dixie.expense_tracker.dto.response.MonthlyExpenseSummaryResponse;
import com.dixie.expense_tracker.service.ExpenseService;
import com.dixie.expense_tracker.dto.response.ExpenseSummaryResponse;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;



@RestController
@RequestMapping("/api/expenses")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService ; 

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(@Valid @RequestBody ExpenseRequest request) {

        ExpenseResponse expenses = expenseService.createExpense(request) ;

        return ResponseEntity.status(HttpStatus.CREATED).body(expenses) ;

    }

    // @GetMapping
    // public ResponseEntity<List<ExpenseResponse>> getAllExpenses() {
    //     List<ExpenseResponse> expenses = expenseService.getAllExpenses() ; 
    //     return ResponseEntity.ok(expenses) ;
    // }

    // @GetMapping
    // public ResponseEntity<Page<ExpenseResponse>> getAllExpenses(
    //         @RequestParam(defaultValue = "0") int page,
    //         @RequestParam(defaultValue = "10") int size
    // ) {

    //     return ResponseEntity.ok(
    //             expenseService.getAllExpenses(page, size)
    //     );
    // }

    @GetMapping
    public ResponseEntity<Page<ExpenseResponse>> getAllExpenses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "expenseDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {

        return ResponseEntity.ok(
                expenseService.getAllExpenses(
                        page,
                        size,
                        sortBy,
                        direction
                )
        );
    }

    @GetMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> getExpenseById(@PathVariable Long expenseId) {
        ExpenseResponse response = expenseService.getExpenseById(expenseId) ;
        return ResponseEntity.ok(response) ;
    }

    @PutMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> updateExpense(@Valid @RequestBody ExpenseRequest request , @PathVariable Long expenseId) {
        ExpenseResponse response = expenseService.updateExpense(expenseId , request) ; 
        return ResponseEntity.ok(response) ;
    }

    @GetMapping("/summary/monthly")
    public ResponseEntity<MonthlyExpenseSummaryResponse>
    getMonthlyExpenseSummary(
            @RequestParam int year,
            @RequestParam int month
    ) {

        MonthlyExpenseSummaryResponse response =
                expenseService.getMonthlyExpenseSummary(
                        year,
                        month
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/summary/monthly/categories")
    public ResponseEntity<List<CategoryExpenseSummaryResponse>>
    getMonthlyCategorySummary(

            @RequestParam int year,
            @RequestParam int month
    ) {

        List<CategoryExpenseSummaryResponse> response =
                expenseService.getMonthlyCategorySummary(
                        year,
                        month
                );

        return ResponseEntity.ok(response);
    }

        @GetMapping("/summary")
        public ResponseEntity<ExpenseSummaryResponse> getExpenseSummary() {

        ExpenseSummaryResponse response =
                expenseService.getExpenseSummary();

        return ResponseEntity.ok(response);
        }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long expenseId) {
        expenseService.deleteExpense(expenseId ) ;
        return ResponseEntity.noContent().build() ;
    }
}
