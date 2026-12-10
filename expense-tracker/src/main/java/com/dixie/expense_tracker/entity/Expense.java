package com.dixie.expense_tracker.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="expenses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Expense {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id ; 

    @Column(nullable=false)
    private String title ; 

    private String description ; 

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount ; 

    @Column(nullable=false)
    private LocalDate expenseDate ; 

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category ; 

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt ; 
    
    private LocalDateTime updatedAt ; 

    //adding user to expense 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @PrePersist
    public void beforeInsert() {
        createdAt = LocalDateTime.now() ; 
        updatedAt = LocalDateTime.now() ; 
    }
    
    @PreUpdate
    public void beforeUpdate() {
        updatedAt = LocalDateTime.now() ; 
    }
    
}
