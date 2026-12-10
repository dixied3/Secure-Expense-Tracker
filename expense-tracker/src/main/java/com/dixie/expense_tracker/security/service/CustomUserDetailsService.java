package com.dixie.expense_tracker.security.service;

import javax.swing.Spring;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.dixie.expense_tracker.dto.request.RegisterRequest;
import com.dixie.expense_tracker.dto.response.UserResponse;
import com.dixie.expense_tracker.entity.User;
import com.dixie.expense_tracker.repository.UserRepository;
import com.dixie.expense_tracker.service.UserService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService{

    private final UserRepository userRepository ;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        User user = userRepository
                        .findByEmail(email)
                        .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email)) ; 


        // Spring Security’s User represents authentication information:
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .disabled(!user.isActive())
                .build();
        
    }

    
    
    
}
