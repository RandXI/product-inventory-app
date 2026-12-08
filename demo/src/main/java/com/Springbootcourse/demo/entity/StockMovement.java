package com.Springbootcourse.demo.entity;

import com.Springbootcourse.demo.enumtypes.StockMovementType;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "stockmovement")

public class StockMovement {
    public Long getId() {
        return id;
    }
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public StockMovementType getMovementType() {
        return movementType;
    }

    public void setMovementType(StockMovementType movementType) {
        this.movementType = movementType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @NotNull
    private Product product;

    @NotNull
    @Positive
    @Column (nullable = false)
    private Integer quantity;

    @Column(name = "reason", nullable = true)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column (name = "movement_type", nullable = false)
     private StockMovementType movementType;

     @Column(name = "created_at", nullable = false)
     private LocalDateTime createdAt;

     @PrePersist
     protected void onCreate() {
        createdAt = LocalDateTime.now();
     }  
}
