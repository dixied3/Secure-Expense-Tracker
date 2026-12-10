package com.dixie.expense_tracker.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dixie.expense_tracker.entity.User;

public interface UserRepository extends JpaRepository<User , Long>{

    Optional<User> findByEmail(String email) ; 

    boolean existsByEmailIgnoreCase(String email) ; 

    Optional<User> findByEmailIgnoreCase(String email) ;  
    
}
