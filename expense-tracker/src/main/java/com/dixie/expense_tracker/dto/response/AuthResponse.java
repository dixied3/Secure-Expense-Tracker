package com.dixie.expense_tracker.dto.response;
  
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {

    private String accessToken;

    private String tokenType;

    private long expiresIn;

    private UserResponse user;
}