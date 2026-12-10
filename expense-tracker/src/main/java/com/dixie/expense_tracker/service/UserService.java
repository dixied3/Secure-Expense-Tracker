package com.dixie.expense_tracker.service;

import com.dixie.expense_tracker.dto.request.RegisterRequest;
import com.dixie.expense_tracker.dto.response.UserResponse;

public interface UserService {

    UserResponse registerUser(RegisterRequest request) ; 
    
}
