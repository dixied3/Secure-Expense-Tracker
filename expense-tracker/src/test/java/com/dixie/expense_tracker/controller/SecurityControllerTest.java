package com.dixie.expense_tracker.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dixie.expense_tracker.security.config.SecurityConfig;
import com.dixie.expense_tracker.security.jwt.JwtService;
import com.dixie.expense_tracker.security.service.CustomUserDetailsService;
import com.dixie.expense_tracker.service.ExpenseService;

@WebMvcTest(ExpenseController.class)
@Import(SecurityConfig.class) // 1. Load your custom security rules
public class SecurityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // 2. Mock required dependencies
    @MockitoBean
    private ExpenseService expenseService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @Test
    @DisplayName("GET /api/expenses without token should be rejected (403 Forbidden)")
    void getExpenses_withoutAuthentication_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isForbidden()); // or isUnauthorized() if AuthenticationEntryPoint is configured
    }

    @Test
    @DisplayName("GET /api/expenses with authenticated user should return 200 OK")
    @WithMockUser(username = "test@gmail.com", roles = {"USER"})
    void getExpenses_withAuthentication_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isOk());
    }
}
