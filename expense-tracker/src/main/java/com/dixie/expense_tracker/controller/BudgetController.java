package com.dixie.expense_tracker.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dixie.expense_tracker.dto.request.BudgetRequest;
import com.dixie.expense_tracker.dto.response.BudgetResponse;
import com.dixie.expense_tracker.dto.response.BudgetStatusResponse;
import com.dixie.expense_tracker.service.BudgetService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RestController 
@RequestMapping("/api/budgets")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor 
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    public ResponseEntity<BudgetResponse> createbudget(@Valid @RequestBody BudgetRequest request) {

        BudgetResponse budgetResponse = budgetService.createBudget(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(budgetResponse);
    }


    @GetMapping
    public ResponseEntity<BudgetResponse> getBudget(@RequestParam int year , @RequestParam int month) {

        return ResponseEntity.ok(budgetService.getBudget(year, month)) ;

    }

    @GetMapping ("/status")
    public ResponseEntity<BudgetStatusResponse> getBudgetStatus(@RequestParam int year , @RequestParam int month) {

        return ResponseEntity.ok(budgetService.getBudgetStatus(year, month)) ;
    }
    
    
}
