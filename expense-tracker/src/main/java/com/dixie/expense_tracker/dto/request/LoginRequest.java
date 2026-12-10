package com.dixie.expense_tracker.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Email format is invalid")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}

// eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJkaXhpZUB0ZXN0LmNvbSIsImlhdCI6MTc4ODUwODUzMiwiZXhwIjoxNzg4NTk0OTMyfQ.Jh1Lf1KXbon9mab3mC_dF8w4SIskJTwNLp09bNPNMeE

// eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhbGV4QHRlc3QuY29tIiwiaWF0IjoxNzg4NTA4Nzc4LCJleHAiOjE3ODg1OTUxNzh9.BIgwxxhq2_Lk7SkTLLtBZ4uOon75qv6HT4EOdiwm7gU