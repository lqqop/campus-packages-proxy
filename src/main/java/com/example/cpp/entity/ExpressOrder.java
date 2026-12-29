package com.example.cpp.entity;

import com.example.cpp.common.OrderStatus;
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
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 非持久化字段：姓名与联系方式，由 Service 层拼装 */
    @Transient
    private String publisherName;
    @Transient
    private String publisherPhone;
    @Transient
    private String courierName;
    @Transient
    private String courierPhone;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) status = OrderStatus.PENDING;
    }
    @PreUpdate
    public void preUpdate() { updatedAt = LocalDateTime.now(); }
}
