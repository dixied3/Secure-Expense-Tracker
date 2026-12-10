package com.dixie.expense_tracker.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dixie.expense_tracker.dto.request.ExpenseRequest;
import com.dixie.expense_tracker.dto.response.CategoryExpenseSummaryResponse;
import com.dixie.expense_tracker.dto.response.ExpenseResponse;
import com.dixie.expense_tracker.dto.response.MonthlyExpenseSummaryResponse;
import com.dixie.expense_tracker.exception.ResourceNotFoundException;
import com.dixie.expense_tracker.security.jwt.JwtService;
import com.dixie.expense_tracker.security.service.CustomUserDetailsService;
import com.dixie.expense_tracker.service.ExpenseService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(ExpenseController.class)
@AutoConfigureMockMvc(addFilters = false) // Disables security filters for unit testing controller logic
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExpenseService expenseService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/expenses - should return 201 Created and response body")
    void createExpense_shouldReturn201() throws Exception {
        ExpenseResponse response = ExpenseResponse.builder()
                .id(1L)
                .title("Lunch")
                .description("Lunch at restaurant")
                .amount(new BigDecimal("250.00"))
                .expenseDate(LocalDate.of(2026, 9, 13))
                .categoryId(2L)
                .categoryName("Food")
                .build();

        when(expenseService.createExpense(any(ExpenseRequest.class)))
                .thenReturn(response);

        ExpenseRequest request = new ExpenseRequest();
        request.setTitle("Lunch");
        request.setDescription("Lunch at restaurant");
        request.setAmount(new BigDecimal("250.00"));
        request.setExpenseDate(LocalDate.of(2026, 9, 13));
        request.setCategoryId(2L);

        mockMvc.perform(
                post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.title").value("Lunch"))
        .andExpect(jsonPath("$.amount").value(250.00))
        .andExpect(jsonPath("$.categoryName").value("Food"));

        verify(expenseService, times(1)).createExpense(any(ExpenseRequest.class));
    }

    @Test
    @DisplayName("POST /api/expenses - invalid body should return 400 Bad Request")
    void createExpense_withInvalidData_shouldReturn400() throws Exception {
        ExpenseRequest request = new ExpenseRequest();
        request.setTitle(""); // Blank title violates @NotBlank
        request.setAmount(new BigDecimal("-100")); // Violates @DecimalMin
        request.setExpenseDate(LocalDate.of(2026, 9, 13));
        request.setCategoryId(2L);

        mockMvc.perform(
                post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/expenses - should return 200 OK with paginated list")
    void getAllExpenses_shouldReturn200() throws Exception {
        ExpenseResponse response = ExpenseResponse.builder()
                .id(1L)
                .title("Lunch")
                .amount(new BigDecimal("250.00"))
                .expenseDate(LocalDate.of(2026, 9, 13))
                .categoryId(2L)
                .categoryName("Food")
                .build();

        Page<ExpenseResponse> page = new PageImpl<>(
                List.of(response),
                PageRequest.of(0, 10),
                1
        );

        when(expenseService.getAllExpenses(0, 10, "expenseDate", "desc"))
                .thenReturn(page);

        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Lunch"));
    }

    @Test
    @DisplayName("GET /api/expenses/{id} - existing ID should return 200 OK")
    void getExpenseById_shouldReturn200() throws Exception {
        ExpenseResponse response = ExpenseResponse.builder()
                .id(1L)
                .title("Lunch")
                .amount(new BigDecimal("250.00"))
                .expenseDate(LocalDate.of(2026, 9, 13))
                .categoryId(2L)
                .categoryName("Food")
                .build();

        when(expenseService.getExpenseById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/expenses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Lunch"));
    }

    @Test
    @DisplayName("GET /api/expenses/{id} - non-existing ID should return 404 Not Found")
    void getExpenseById_whenNotFound_shouldReturn404() throws Exception {
        when(expenseService.getExpenseById(99L))
                .thenThrow(new ResourceNotFoundException("Expense not found with id: 99"));

        mockMvc.perform(get("/api/expenses/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Expense not found with id: 99"));
    }

    @Test
    @DisplayName("PUT /api/expenses/{id} - valid request should return 200 OK")
    void updateExpense_shouldReturn200() throws Exception {
        ExpenseResponse updatedResponse = ExpenseResponse.builder()
                .id(1L)
                .title("Dinner")
                .amount(new BigDecimal("500.00"))
                .expenseDate(LocalDate.of(2026, 9, 13))
                .categoryId(2L)
                .categoryName("Food")
                .build();

        when(expenseService.updateExpense(eq(1L), any(ExpenseRequest.class)))
                .thenReturn(updatedResponse);

        ExpenseRequest request = new ExpenseRequest();
        request.setTitle("Dinner");
        request.setDescription("Dinner with family");
        request.setAmount(new BigDecimal("500.00"));
        request.setExpenseDate(LocalDate.of(2026, 9, 13));
        request.setCategoryId(2L);

        mockMvc.perform(
                put("/api/expenses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.title").value("Dinner"))
        .andExpect(jsonPath("$.amount").value(500.00));

        verify(expenseService, times(1)).updateExpense(eq(1L), any(ExpenseRequest.class));
    }

    @Test
    @DisplayName("DELETE /api/expenses/{id} - should return 204 No Content")
    void deleteExpense_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/expenses/1"))
                .andExpect(status().isNoContent());

        verify(expenseService, times(1)).deleteExpense(1L);
    }

    @Test
    @DisplayName("GET /api/expenses/summary/monthly - should return 200 OK with summary")
    void getMonthlyExpenseSummary_shouldReturn200() throws Exception {
        MonthlyExpenseSummaryResponse summary = MonthlyExpenseSummaryResponse.builder()
                .year(2026)
                .month(9)
                .totalSpent(new BigDecimal("1500.00"))
                .expenseCount(5)
                .build();

        when(expenseService.getMonthlyExpenseSummary(2026, 9))
                .thenReturn(summary);

        mockMvc.perform(
                get("/api/expenses/summary/monthly")
                        .param("year", "2026")
                        .param("month", "9")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.year").value(2026))
        .andExpect(jsonPath("$.month").value(9))
        .andExpect(jsonPath("$.totalSpent").value(1500.00))
        .andExpect(jsonPath("$.expenseCount").value(5));
    }

    @Test
    @DisplayName("GET /api/expenses/summary/monthly/categories - should return 200 OK with category breakdown")
    void getMonthlyCategorySummary_shouldReturn200() throws Exception {
        CategoryExpenseSummaryResponse catSummary = CategoryExpenseSummaryResponse.builder()
                .categoryId(2L)
                .categoryName("Food")
                .totalSpent(new BigDecimal("800.00"))
                .expenseCount(3)
                .build();

        when(expenseService.getMonthlyCategorySummary(2026, 9))
                .thenReturn(List.of(catSummary));

        mockMvc.perform(
                get("/api/expenses/summary/monthly/categories")
                        .param("year", "2026")
                        .param("month", "9")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].categoryId").value(2))
        .andExpect(jsonPath("$[0].categoryName").value("Food"))
        .andExpect(jsonPath("$[0].totalSpent").value(800.00))
        .andExpect(jsonPath("$[0].expenseCount").value(3));
    }
}
