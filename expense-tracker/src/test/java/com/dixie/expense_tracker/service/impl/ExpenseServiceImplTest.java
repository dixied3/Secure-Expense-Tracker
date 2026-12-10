package com.dixie.expense_tracker.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.dixie.expense_tracker.dto.request.ExpenseRequest;
import com.dixie.expense_tracker.dto.response.ExpenseResponse;
import com.dixie.expense_tracker.entity.Category;
import com.dixie.expense_tracker.entity.Expense;
import com.dixie.expense_tracker.entity.User;
import com.dixie.expense_tracker.repository.CategoryRepository;
import com.dixie.expense_tracker.repository.ExpenseRepository;
import com.dixie.expense_tracker.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceImplTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ExpenseServiceImpl expenseService;


    @BeforeEach
    void setUp() {

        when(securityContext.getAuthentication())
                .thenReturn(authentication);

        when(authentication.getName())
                .thenReturn("test@gmail.com");

        SecurityContextHolder.setContext(securityContext);
    }


    @AfterEach
    void tearDown() {

        SecurityContextHolder.clearContext();
    }


    @Test
    void createExpense_shouldCreateExpenseSuccessfully() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@gmail.com");

        Category category = new Category();
        category.setId(2L);
        category.setName("Food");

        ExpenseRequest request = new ExpenseRequest();

        request.setTitle("Lunch");
        request.setDescription("Lunch at restaurant");
        request.setAmount(new BigDecimal("250"));
        request.setExpenseDate(LocalDate.of(2026, 9, 12));
        request.setCategoryId(2L);


        when(userRepository.findByEmailIgnoreCase("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(category));


        Expense savedExpense = Expense.builder()
                .id(10L)
                .title("Lunch")
                .description("Lunch at restaurant")
                .amount(new BigDecimal("250"))
                .expenseDate(LocalDate.of(2026, 9, 12))
                .category(category)
                .user(user)
                .build();


        when(expenseRepository.save(any(Expense.class)))
                .thenReturn(savedExpense);


        ExpenseResponse response =
                expenseService.createExpense(request);


        assertNotNull(response);

        assertEquals(10L, response.getId());

        assertEquals("Lunch", response.getTitle());

        assertEquals(
                new BigDecimal("250"),
                response.getAmount()
        );

        assertEquals(
                2L,
                response.getCategoryId()
        );

        assertEquals(
                "Food",
                response.getCategoryName()
        );


        //in easy language it means that we are checking if the save method of the expenseRepository was called exactly once with any instance of the Expense class as an argument. This is a way to verify that the createExpense method in the ExpenseServiceImpl class is correctly saving the expense to the repository.
        verify(expenseRepository, times(1))
                .save(any(Expense.class));
    }
}