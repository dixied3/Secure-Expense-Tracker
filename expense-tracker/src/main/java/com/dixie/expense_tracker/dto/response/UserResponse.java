package com.dixie.expense_tracker.dto.response;

import java.time.LocalDateTime;

import com.dixie.expense_tracker.entity.Role;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Builder
@Getter
public class UserResponse {

    private Long id ; 
    private String name ; 
    private String email ;
    private Role role ;
    private LocalDateTime createdAt ;
    private boolean active ; 
    
}
