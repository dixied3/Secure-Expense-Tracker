package com.dixie.expense_tracker.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.dixie.expense_tracker.entity.Expense;
import com.dixie.expense_tracker.entity.User;
import com.dixie.expense_tracker.repository.projection.ExpenseSummaryProjection;

public interface ExpenseRepository extends JpaRepository<Expense, Long>{

    List<Expense> findAllByUserId(Long userId);    

    // Give me expense 10 only if it belongs to this logged-in user.
    Optional<Expense> findByIdAndUserId(Long expenseId,Long userId);

    List<Expense> findAllByUser(User user);

    //page helps in pagination and sorting
    //pagable is an interface that provides pagination information such as page number, page size, and sorting options.
    Page<Expense> findAllByUserId( Long userId , Pageable pageable);

    // Page<ExpenseResponse> getAllExpenses(
    //     int page,
    //     int size,
    //     String sortBy,
    //     String direction
    // );

  //this method will return a page of expenses for a specific user and category, based on the provided userId, categoryId, and pagination information.
    // then we can support GET /api/expenses?categoryId=2
    Page<Expense> findAllByUserIdAndCategoryId(
        Long userId,
        Long categoryId,
        Pageable pageable
    );

    @Query("""
        SELECT
            SUM(e.amount) AS totalSpent,
            COUNT(e) AS expenseCount
        FROM Expense e
        WHERE e.user.id = :userId
        """)
    ExpenseSummaryProjection getExpenseSummaryByUserId(
            @Param("userId") Long userId
    );

    @Query("""
            SELECT
                SUM(e.amount) AS totalSpent,
                COUNT(e) AS expenseCount
            FROM Expense e
            WHERE e.user.id = :userId
            AND e.expenseDate BETWEEN :startDate AND :endDate
            """)
    ExpenseSummaryProjection getMonthlyExpenseSummary(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    List<Expense> findAllByUserIdAndExpenseDateBetween(
        Long userId,
        LocalDate startDate,
        LocalDate endDate
);

}
