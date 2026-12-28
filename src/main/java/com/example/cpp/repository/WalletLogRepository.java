package com.example.cpp.repository;

import com.example.cpp.entity.WalletLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletLogRepository extends JpaRepository<WalletLog, Long> {
    boolean existsByUserIdAndOrderIdAndDirection(Long userId, Long orderId, String direction);
    Page<WalletLog> findByUserIdOrderByIdDesc(Long userId, Pageable pageable);
}
