package com.dixie.expense_tracker.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.dixie.expense_tracker.dto.request.BudgetRequest;
import com.dixie.expense_tracker.dto.response.BudgetResponse;
import com.dixie.expense_tracker.dto.response.BudgetStatusResponse;
import com.dixie.expense_tracker.entity.Budget;
import com.dixie.expense_tracker.entity.User;
import com.dixie.expense_tracker.exception.DuplicateResourceException;
import com.dixie.expense_tracker.exception.ResourceNotFoundException;
import com.dixie.expense_tracker.repository.BudgetRepository;
import com.dixie.expense_tracker.repository.ExpenseRepository;
import com.dixie.expense_tracker.repository.UserRepository;
import com.dixie.expense_tracker.service.BudgetService;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import com.dixie.expense_tracker.entity.Expense;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
// @NoArgsConstructor 
public class BudgetServiceImpl implements BudgetService{

    private final BudgetRepository budgetRepository; 
    private final UserRepository userRepository ; 
    private final ExpenseRepository expenseRepository ;

    @Override
    public BudgetResponse createBudget(BudgetRequest request) {
        
        User currentUser = getCurrentUser() ; 

        // boolean alreadyExists = budgetRepository.existsByUserIdAndYearAndMonth(currentUser.getId(), request.getYear(), request.getMonth()) ; 

        // if (alreadyExists) {
        //     throw new DuplicateResourceException(
        //             "Budget already exists for "
        //                     + request.getMonth()
        //                     + "/"
        //                     + request.getYear()
        //     );
        // }

        Optional<Budget> existingBudget = budgetRepository.findByUserIdAndYearAndMonth(
        currentUser.getId(), request.getYear(), request.getMonth());
        if (existingBudget.isPresent()) {
        Budget budgetToUpdate = existingBudget.get();
        budgetToUpdate.setAmount(request.getAmount());
        return mapToResponse(budgetRepository.save(budgetToUpdate));
        }

        Budget budget = Budget.builder()
                .user(currentUser)
                .amount(request.getAmount())
                .year(request.getYear())
                .month(request.getMonth())
                .build();

        Budget savedBudget = budgetRepository.save(budget) ; 

        return mapToResponse(savedBudget) ; 

    }

        @Override
    @Transactional(readOnly = true)
    public BudgetResponse getBudget(
            int year,
            int month
    ) {

        User currentUser = getCurrentUser();

        Budget budget =
                budgetRepository
                        .findByUserIdAndYearAndMonth(
                                currentUser.getId(),
                                year,
                                month
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Budget not found"
                                )
                        );

        return mapToResponse(budget);
    }



    @Override
    @Transactional(readOnly = true)
    public BudgetStatusResponse getBudgetStatus(int year, int month) {

        User currentUser = getCurrentUser() ; 

        Budget budget =
                budgetRepository
                        .findByUserIdAndYearAndMonth(
                                currentUser.getId(),
                                year,
                                month
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Budget not found"
                                )
                        );
        
        LocalDate startDate = LocalDate.of(year , month , 1) ; 

        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth()) ;

        List<Expense> expenses = expenseRepository.findAllByUserIdAndExpenseDateBetween(currentUser.getId(), startDate, endDate) ; 

        BigDecimal spentAmount = BigDecimal.ZERO ; 

        for(Expense expense : expenses) {
            spentAmount = spentAmount.add(expense.getAmount()) ; 
        }

        BigDecimal remainingAmount = budget.getAmount().subtract(spentAmount) ; 

        boolean exceeded =spentAmount.compareTo(budget.getAmount()) > 0;

        return BudgetStatusResponse.builder()
                .year(year)
                .month(month)
                .budgetAmount(budget.getAmount())
                .spentAmount(spentAmount)
                .remainingAmount(remainingAmount)
                .exceeded(exceeded)
                .build();
        
    }

    private User getCurrentUser() {

        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        return userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated user not found"
                        )
                );
    }

    private BudgetResponse mapToResponse(Budget budget) {
        return BudgetResponse.builder()
                .id(budget.getId())
                .amount(budget.getAmount())
                .year(budget.getYear())
                .month(budget.getMonth())
                .createdAt(budget.getCreatedAt())
                .updatedAt(budget.getUpdatedAt())
                .build();
    }



    
}
 