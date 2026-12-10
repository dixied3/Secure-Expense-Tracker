package com.dixie.expense_tracker.service;

import java.util.List;

import com.dixie.expense_tracker.dto.request.CategoryRequest;
import com.dixie.expense_tracker.dto.response.CategoryResponse;

public interface CategoryService {

    CategoryResponse createCategory(CategoryRequest request) ; 

    List<CategoryResponse> getAllCategories() ; 

    CategoryResponse getCategoryById(Long categoryId) ;

    CategoryResponse updateCategory(Long categoryId ,CategoryRequest request) ; 

    void deleteCategory(Long categoryId) ; 
    
    
}
