package com.example.cpp.service;

import com.example.cpp.common.OrderStatus;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.entity.OrderAppeal;
import com.example.cpp.repository.ExpressOrderRepository;
import com.example.cpp.repository.OrderAppealRepository;
import com.example.cpp.repository.SysUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AppealService {

    private final OrderAppealRepository appealRepository;
    private final ExpressOrderRepository orderRepository;
    private final SysUserRepository userRepository;

    public AppealService(OrderAppealRepository appealRepository,
                         ExpressOrderRepository orderRepository,
                         SysUserRepository userRepository) {
        this.appealRepository = appealRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    public OrderAppeal submit(OrderAppeal appeal, Long applicantId) {
        ExpressOrder order = orderRepository.findById(appeal.getOrderId())
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        appeal.setApplicantId(applicantId);
        appeal.setStatus("待审核");
        return appealRepository.save(appeal);
    }

    public Page<OrderAppeal> list(String status, int page, int size) {
        PageRequest p = PageRequest.of(page, size);
        if (status != null && !status.isBlank()) {
            return appealRepository.findByStatus(status, p);
        }
        return appealRepository.findAll(p);
    }

    @Transactional
    public OrderAppeal approve(Long appealId, String remark, Long adminId) {
        assertAdmin(adminId);
        OrderAppeal appeal = appealRepository.findById(appealId)
                .orElseThrow(() -> new RuntimeException("申诉不存在"));
        if (!"待审核".equals(appeal.getStatus())) {
            throw new RuntimeException("该申诉已处理");
        }
        ExpressOrder order = orderRepository.findById(appeal.getOrderId())
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (OrderStatus.FINISHED.equals(order.getStatus()) || OrderStatus.CANCELLED.equals(order.getStatus())) {
            throw new RuntimeException("已完成/已取消订单不可再取消");
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledReason("管理员审核通过：" + appeal.getReason());
        orderRepository.save(order);

        appeal.setStatus("已通过");
        appeal.setAdminId(adminId);
        appeal.setHandleRemark(remark);
        appeal.setHandledAt(LocalDateTime.now());
        return appealRepository.save(appeal);
    }

    public OrderAppeal reject(Long appealId, String remark, Long adminId) {
        assertAdmin(adminId);
        OrderAppeal appeal = appealRepository.findById(appealId)
                .orElseThrow(() -> new RuntimeException("申诉不存在"));
        if (!"待审核".equals(appeal.getStatus())) {
            throw new RuntimeException("该申诉已处理");
        }
        appeal.setStatus("已驳回");
        appeal.setAdminId(adminId);
        appeal.setHandleRemark(remark);
        appeal.setHandledAt(LocalDateTime.now());
        return appealRepository.save(appeal);
    }

    private void assertAdmin(Long userId) {
        String role = userRepository.findById(userId)
                .map(u -> u.getRole()).orElse("USER");
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("仅管理员可审核");
        }
    }

    public Page<ExpressOrder> search(String status, String building, int page, int size) {
        PageRequest p = PageRequest.of(page, size);
        if (status != null && !status.isBlank() && building != null && !building.isBlank()) {
            return orderRepository.findByStatusAndDeliveryBuilding(status, building, p);
        }
        if (status != null && !status.isBlank()) {
            return orderRepository.findByStatus(status, p);
        }
        if (building != null && !building.isBlank()) {
            return orderRepository.findByDeliveryBuilding(building, p);
        }
        return orderRepository.findAll(p);
    }

    public java.util.Map<String, Object> personalStats(Long courierId) {
        long finishedCount = orderRepository.countByCourierIdAndStatus(courierId, OrderStatus.FINISHED);
        java.math.BigDecimal totalIncome = orderRepository.sumFinishedReward(courierId);
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("finishedCount", finishedCount);
        map.put("totalIncome", totalIncome);
        return map;
    }
}