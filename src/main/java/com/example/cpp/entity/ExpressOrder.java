package com.example.cpp.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "express_order")
@Data
public class ExpressOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderNo;
    private String pickupCode;
    private String pickupAddress;
    private String deliveryBuilding;
    private String deliveryAddress;
    private Long publisherId;
    private Long courierId;
    private String status;
    private BigDecimal reward;
    private LocalDateTime timeoutAt;
    private String cancelledReason;
    private Integer version = 0;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) status = "待接单";
        if (version == null) version = 0;
    }
    @PreUpdate
    public void preUpdate() { updatedAt = LocalDateTime.now(); }
}
