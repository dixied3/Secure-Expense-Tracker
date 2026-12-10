package com.dixie.expense_tracker.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dixie.expense_tracker.entity.Budget;

public interface BudgetRepository
        extends JpaRepository<Budget, Long> {

    Optional<Budget>
    findByUserIdAndYearAndMonth(
            Long userId,
            int year,
            int month
    );

    boolean existsByUserIdAndYearAndMonth(
            Long userId,
            int year,
            int month
    );
}