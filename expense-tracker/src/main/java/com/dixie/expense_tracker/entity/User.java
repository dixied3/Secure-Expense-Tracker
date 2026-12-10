package com.dixie.expense_tracker.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity

@Table(name = "users",uniqueConstraints = { @UniqueConstraint(name = "uk_users_email",columnNames = "email")})


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id ; 

    @Column(nullable = false , length = 100)
    private String name ; 

    @Column(nullable = false , length = 100 , unique = true)
    private String email ; 

    @Column(nullable = false ,length = 100)
    @Size(min = 5)
    private String password ; 


    // Without EnumType.STRING, JPA may store numbers:

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    private Role role ; 

    @Column(nullable = false)
    private boolean active; 

    @Column(
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt ; 

    private LocalDateTime updatedAt ; 

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now() ; 
        this.updatedAt = LocalDateTime.now() ; 
        active = true ; 
        if(role == null) {
            role = Role.USER ; 
        }
    }

    @PreUpdate
    public void beforeUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
}
