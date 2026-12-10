package com.dixie.expense_tracker.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CategoryResponse {

    private Long id ; 

    private String name ; 
    
}
