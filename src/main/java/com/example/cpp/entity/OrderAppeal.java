package com.example.cpp.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_appeal")
@Data
public class OrderAppeal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId;
    private Long applicantId;
    private String appealType;
    private String reason;
    private String status;
    private Long adminId;
    private String handleRemark;
    private LocalDateTime createdAt;
    private LocalDateTime handledAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        if (status == null) status = "待审核";
    }
}