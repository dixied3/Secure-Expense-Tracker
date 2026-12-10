package com.dixie.expense_tracker.service;

import com.dixie.expense_tracker.dto.request.LoginRequest;
import com.dixie.expense_tracker.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse login(LoginRequest request) ; 
    
}
