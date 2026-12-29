package com.example.cpp.repository;

import com.example.cpp.entity.OrderAppeal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderAppealRepository extends JpaRepository<OrderAppeal, Long> {
    Page<OrderAppeal> findByStatus(String status, Pageable pageable);
    Page<OrderAppeal> findByApplicantIdOrderByIdDesc(Long applicantId, Pageable pageable);
    long countByOrderIdAndStatus(Long orderId, String status);
}