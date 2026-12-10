package com.dixie.expense_tracker.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dixie.expense_tracker.dto.request.ExpenseRequest;
import com.dixie.expense_tracker.dto.response.CategoryExpenseSummaryResponse;
import com.dixie.expense_tracker.dto.response.ExpenseResponse;
import com.dixie.expense_tracker.dto.response.ExpenseSummaryResponse;
import com.dixie.expense_tracker.dto.response.MonthlyExpenseSummaryResponse;
import com.dixie.expense_tracker.entity.Category;
import com.dixie.expense_tracker.entity.Expense;
import com.dixie.expense_tracker.entity.User;
import com.dixie.expense_tracker.exception.ResourceNotFoundException;
import com.dixie.expense_tracker.repository.CategoryRepository;
import com.dixie.expense_tracker.repository.ExpenseRepository;
import com.dixie.expense_tracker.repository.UserRepository;
import com.dixie.expense_tracker.repository.projection.ExpenseSummaryProjection;
import com.dixie.expense_tracker.service.ExpenseService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseServiceImpl implements ExpenseService{

    private final ExpenseRepository expenseRepository ; 
    private final CategoryRepository categoryRepository ; 
    private final UserRepository userRepository;



    @Override
    public ExpenseResponse createExpense(ExpenseRequest request) {
        

        //Service looks up the requested category.
        Category category = findCategoryById(request.getCategoryId());


        //Service identifies the currently authenticated user.
        User currentUser = getCurrentUser();
        log.info("Creating expense for user {}", currentUser.getId());


        Expense expense = Expense.builder()
                        .title(request.getTitle())
                        .description(request.getDescription())
                        .amount(request.getAmount())
                        .expenseDate(request.getExpenseDate())
                        .category(category)
                        .user(currentUser)
                        .build();

        // expense dosent have createdAt and updatedAt because of @PrePersist and @PreUpdate annotations in Expense entity class
        //saved has it 
        Expense savedExpense = expenseRepository.save(expense);

        log.info(
                "Expense created successfully with ID {} for user {}",
                savedExpense.getId(),
                currentUser.getId()
        );
    
        return mapToResponse(savedExpense);
    }

    // @Override
    // public List<ExpenseResponse> getAllExpenses() {

    //     User currentUser = getCurrentUser();

    //     List<Expense> expenses =
    //             expenseRepository.findAllByUserId(currentUser.getId());

    //     List<ExpenseResponse> expenseResponses = new ArrayList<>();

    //     for (Expense expense : expenses) {
    //         ExpenseResponse response = mapToResponse(expense);
    //         expenseResponses.add(response);
    //     }

    //     return expenseResponses;
    // }

//     @Override
//     public Page<ExpenseResponse> getAllExpenses(
//             int page,
//             int size,
//             String sortBy,
//             String direction
//     ) {
    
//         User currentUser = getCurrentUser();
    
//         Sort.Direction sortDirection;
    
//         if (direction.equalsIgnoreCase("asc")) {
//             sortDirection = Sort.Direction.ASC;
//         } else {
//             sortDirection = Sort.Direction.DESC;
//         }
    
//         Sort sort =
//                 Sort.by(sortDirection, sortBy);
    
//         Pageable pageable =
//                 PageRequest.of(
//                         page,
//                         size,
//                         sort
//                 );
    
//         Page<Expense> expensePage =
//                 expenseRepository.findAllByUserId(
//                         currentUser.getId(),
//                         pageable
//                 );
    
//         return expensePage.map(this::mapToResponse);
//     }

@Override
public Page<ExpenseResponse> getAllExpenses(
        int page,
        int size,
        String sortBy,
        String direction
) {

    User currentUser = getCurrentUser();

    log.info(
        "Fetching expenses for user {} - page {}, size {}, sortBy {}, direction {}",
        currentUser.getId(),
        page,
        size,
        sortBy,
        direction
);

    Sort.Direction sortDirection;

    if (direction.equalsIgnoreCase("asc")) {
        sortDirection = Sort.Direction.ASC;
    } else {
        sortDirection = Sort.Direction.DESC;
    }


// "Create a sorting configuration that sorts expenses by the amount field in ascending order."
    Sort sort = Sort.by(
            sortDirection,
            sortBy
    );

    Pageable pageable = PageRequest.of(
            page,
            size,
            sort
    );

    Page<Expense> expenses =
            expenseRepository.findAllByUserId(
                    currentUser.getId(),
                    pageable
            );

            log.info(
                "Fetched {} expenses for user {}",
                expenses.getNumberOfElements(),
                currentUser.getId()
        );

    return expenses.map(this::mapToResponse);
}

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long expenseId) {
        log.info("Fetching expense with ID {}", expenseId);
        Expense expense = findExpenseById(expenseId);
        return mapToResponse(expense);   
    }

    @Override
    public ExpenseResponse updateExpense(Long expenseId, ExpenseRequest request) {
        Expense expense = findExpenseById(expenseId);

        Category category = findCategoryById(request.getCategoryId());

        User currentUser = getCurrentUser();

    log.info(
            "Updating expense {} for user {}",
            expenseId,
            currentUser.getId()
    );


        expense.setTitle(request.getTitle());
        expense.setDescription(request.getDescription());   
        expense.setAmount(request.getAmount());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setCategory(category);

        Expense updatedExpense = expenseRepository.save(expense) ;

        log.info(
                "Expense {} updated successfully for user {}",
                expenseId,
                currentUser.getId()
        );

        return mapToResponse(updatedExpense);
    }

    @Override
    public void deleteExpense(Long expenseId) {

        User currentUser = getCurrentUser() ; 
        log.info(
                "Deleting expense {} for user {}",
                expenseId,
                currentUser.getId()
        );
        Expense expense = findExpenseById(expenseId);
        expenseRepository.deleteById(expenseId);
        System.out.println("Expense deleted");
        log.info(
                "Expense {} deleted successfully for user {}",
                expenseId,
                currentUser.getId()
        );
    }


    //only related user can get the expense by 
    private Expense findExpenseById(Long expenseId) {

        User currentUser = getCurrentUser();
    
        return expenseRepository.findByIdAndUserId(
                expenseId,
                currentUser.getId()
        ).orElseThrow(() -> {
    
            log.warn(
                    "Expense {} not found for user {}",
                    expenseId,
                    currentUser.getId()
            );
    
            return new ResourceNotFoundException(
                    "Expense not found with ID: " + expenseId
            );
        });
    }

    private Category findCategoryById(Long categoryId) {

        // return categoryRepository.findById(categoryId)
        //         .orElseThrow(() -> new ResourceNotFoundException(
        //                 "Category not found with ID: " + categoryId
        //         ));

        return categoryRepository.findById(categoryId).orElseThrow(() -> {
                log.warn("Category not found with ID {}" , categoryId) ; 

                return new ResourceNotFoundException(
                        "Category not found with ID: " + categoryId
                );
                
        }) ; 

    }


        //fetching the current user 
    private User getCurrentUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository
                .findByEmailIgnoreCase(email)  //user obj. is returned 
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated user not found"
                        )
                );
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseSummaryResponse getExpenseSummary() {

        User currentUser =
                getCurrentUser();

                log.info(
                        "Generating expense summary for user {}",
                        currentUser.getId()
                );

        ExpenseSummaryProjection summary =
                expenseRepository.getExpenseSummaryByUserId(
                        currentUser.getId()
                );

        BigDecimal totalSpent =
                summary.getTotalSpent();

        if (totalSpent == null) {
            totalSpent = BigDecimal.ZERO;
        }

        long expenseCount =
                summary.getExpenseCount() != null
                        ? summary.getExpenseCount()
                        : 0L;

        return ExpenseSummaryResponse.builder()
                .totalSpent(totalSpent)
                .expenseCount(expenseCount)
                .build();
    }

    @Override
        @Transactional(readOnly = true)
        public MonthlyExpenseSummaryResponse getMonthlyExpenseSummary(
                int year,
                int month
        ) {

        User currentUser = getCurrentUser();


        log.info(
                "Generating monthly expense summary for user {} - {}/{}",
                currentUser.getId(),
                month,
                year
        );

        LocalDate startDate =
                LocalDate.of(year, month, 1);

        LocalDate endDate =
                startDate.withDayOfMonth(
                        startDate.lengthOfMonth()
                );

        ExpenseSummaryProjection summary =
                expenseRepository.getMonthlyExpenseSummary(
                        currentUser.getId(),
                        startDate,
                        endDate
                );

        BigDecimal totalSpent =
                summary.getTotalSpent();

        if (totalSpent == null) {
                totalSpent = BigDecimal.ZERO;
        }

        long expenseCount =
                summary.getExpenseCount() != null
                        ? summary.getExpenseCount()
                        : 0L;

        return MonthlyExpenseSummaryResponse.builder()
                .year(year)
                .month(month)
                .totalSpent(totalSpent)
                .expenseCount(expenseCount)
                .build();
        }



        @Override
@Transactional(readOnly = true)
public List<CategoryExpenseSummaryResponse>
getMonthlyCategorySummary(
        int year,
        int month
) {

    User currentUser = getCurrentUser();

    LocalDate startDate =
            LocalDate.of(year, month, 1);

    LocalDate endDate =
            startDate.withDayOfMonth(
                    startDate.lengthOfMonth()
            );

    List<Expense> expenses =
            expenseRepository
                    .findAllByUserIdAndExpenseDateBetween(
                            currentUser.getId(),
                            startDate,
                            endDate
                    );

    Map<Long, BigDecimal> categoryTotals =
            new HashMap<>();

    Map<Long, Long> categoryCounts =
            new HashMap<>();

    Map<Long, String> categoryNames =
            new HashMap<>();

    for (Expense expense : expenses) {

        Long categoryId =
                expense.getCategory().getId();

        String categoryName =
                expense.getCategory().getName();

        BigDecimal amount =
                expense.getAmount();

        // save category name
        categoryNames.put(
                categoryId,
                categoryName
        );

        // add amount
        BigDecimal currentTotal =
                categoryTotals.getOrDefault(
                        categoryId,
                        BigDecimal.ZERO
                );

        categoryTotals.put(
                categoryId,
                currentTotal.add(amount)
        );

        // increase expense count
        long currentCount =
                categoryCounts.getOrDefault(
                        categoryId,
                        0L
                );

        categoryCounts.put(
                categoryId,
                currentCount + 1
        );
    }

    List<CategoryExpenseSummaryResponse> response =
            new ArrayList<>();

    for (Long categoryId : categoryTotals.keySet()) {

        CategoryExpenseSummaryResponse summary =
                CategoryExpenseSummaryResponse.builder()
                        .categoryId(categoryId)
                        .categoryName(
                                categoryNames.get(categoryId)
                        )
                        .totalSpent(
                                categoryTotals.get(categoryId)
                        )
                        .expenseCount(
                                categoryCounts.get(categoryId)
                        )
                        .build();

        response.add(summary);
    }

    return response;
}

    //this function is used to map the Expense entity to ExpenseResponse DTO beacause we dont want to expose the entity directly to the client
    private ExpenseResponse mapToResponse(Expense expense) {

        return ExpenseResponse.builder()
                .id(expense.getId())
                .title(expense.getTitle())
                .description(expense.getDescription())
                .amount(expense.getAmount())
                .expenseDate(expense.getExpenseDate())
                .categoryId(expense.getCategory().getId())
                .categoryName(expense.getCategory().getName())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }
    
}
