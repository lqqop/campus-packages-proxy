package com.example.cpp.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallet_log",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id","order_id","direction"}))
@Data
public class WalletLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;
    @Column(name = "order_id")
    private Long orderId;
    private String direction;
    private BigDecimal amount;
    @Column(name = "balance_after")
    private BigDecimal balanceAfter;
    private String remark;
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }
    // getter/setter
}