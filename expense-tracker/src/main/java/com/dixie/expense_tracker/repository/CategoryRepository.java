package com.dixie.expense_tracker.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dixie.expense_tracker.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long>{

    Optional<Category> findByNameIgnoreCase(String name) ;

    boolean existsByNameIgnoreCase(String name) ; 
    
}
