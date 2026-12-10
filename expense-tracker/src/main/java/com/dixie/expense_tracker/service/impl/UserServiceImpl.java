package com.dixie.expense_tracker.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dixie.expense_tracker.dto.request.RegisterRequest;
import com.dixie.expense_tracker.dto.response.UserResponse;
import com.dixie.expense_tracker.entity.Role;
import com.dixie.expense_tracker.entity.User;
import com.dixie.expense_tracker.exception.DuplicateResourceException;
import com.dixie.expense_tracker.repository.UserRepository;
import com.dixie.expense_tracker.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService{
 
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public UserResponse registerUser(RegisterRequest request) {
        
        String normalizedEmail = request.getEmail().toLowerCase().trim() ; 


        //chk if mail already exists
        if(userRepository.existsByEmailIgnoreCase(normalizedEmail)){
            throw new DuplicateResourceException("User already exists with email " + request.getEmail()) ; 
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword()) ;

        User user = User.builder()  
                        .name(request.getName().trim())
                        .email(request.getEmail()) 
                        .password(encodedPassword)
                        .role(Role.USER)
                        .active(true) 
                        .build() ; 
        User savedUser = userRepository.save(user) ;

        return mapToResponse(savedUser) ;


    }

    public UserResponse mapToResponse(User user) {
        return UserResponse.builder()
        .id(user.getId())
        .name(user.getName())
        .email(user.getEmail())
        .role(user.getRole())
        .active(user.isActive())
        .createdAt(user.getCreatedAt())
        .build();
    }
    
}
