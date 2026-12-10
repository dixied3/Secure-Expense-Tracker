package com.dixie.expense_tracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryRequest {

    @NotBlank(message="Category name is required")
    @Size(min = 3 , max = 20 , message = "Category name must be between 3 and 20 characters")
    
    private String name ; 

    
}
