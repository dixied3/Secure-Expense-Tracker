package com.dixie.expense_tracker.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dixie.expense_tracker.dto.request.CategoryRequest;
import com.dixie.expense_tracker.dto.response.CategoryResponse;
import com.dixie.expense_tracker.entity.Category;
import com.dixie.expense_tracker.exception.DuplicateResourceException;
import com.dixie.expense_tracker.exception.ResourceNotFoundException;
import com.dixie.expense_tracker.repository.CategoryRepository;
import com.dixie.expense_tracker.service.CategoryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService{

    private final CategoryRepository categoryRepository;

    @Override
    public CategoryResponse createCategory(CategoryRequest request) {

        String categoryName = request.getName() ; 

        if(categoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new DuplicateResourceException("Category already exists with name : " + categoryName) ; 
        }

        Category category = Category.builder()
                .name(categoryName)
                .build() ; 
        
        Category savedCategory = categoryRepository.save(category) ; 

        return mapToResponse(savedCategory) ; 
        
    }

    @Override
    public List<CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAll() ; 
        List<CategoryResponse> response = new ArrayList<>();
        for(Category category : categories) {
            response.add(mapToResponse(category)) ; 
        }
        return response ; 
    }

    @Override
    public CategoryResponse getCategoryById(Long categoryId) {
        
        Category category = findCategoryById(categoryId) ; 

        return mapToResponse(category) ; 

    }

    @Override
    public CategoryResponse updateCategory(Long categoryId, CategoryRequest request) {

        Category category = findCategoryById(categoryId) ; 

        String newCategoryName = request.getName() ;
        boolean changed = true ; 
        
        //checked if same name provided in the updated name 
        if(newCategoryName.trim().equalsIgnoreCase(category.getName().trim())) {
            changed = false ; 
        }
        
        if(changed && categoryRepository.existsByNameIgnoreCase(newCategoryName)) {
            throw new DuplicateResourceException("Category "+ newCategoryName + " already exists") ;
        }

        category.setName(newCategoryName) ;

        Category updatedCategory = categoryRepository.save(category) ;

        return mapToResponse(updatedCategory) ; 

    }

    @Override
    public void deleteCategory(Long categoryId) {
        
        Category category = findCategoryById(categoryId) ;

        categoryRepository.delete(category);

        
    }

    private Category findCategoryById(Long categoryId) {

        Optional<Category> optionalCategory = categoryRepository.findById(categoryId);
    
        if (optionalCategory.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Category not found with ID: " + categoryId
            );
        }
    
        return optionalCategory.get();
    }

 
    public CategoryResponse mapToResponse(Category category) {
        CategoryResponse response = CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName()) 
                .build() ; 

        return response ; 
    }

    
}
