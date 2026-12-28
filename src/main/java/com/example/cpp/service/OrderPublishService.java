package com.example.cpp.service;

import com.example.cpp.common.OrderStatus;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.repository.ExpressOrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderPublishService {

    private final ExpressOrderRepository orderRepository;

    public OrderPublishService(ExpressOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public ExpressOrder publish(ExpressOrder order, Long publisherId) {
        if (order.getPickupCode() == null || order.getPickupCode().isBlank()) {
            throw new RuntimeException("取件码不能为空");
        }
        if (order.getDeliveryAddress() == null || order.getDeliveryAddress().isBlank()) {
            throw new RuntimeException("送达地址不能为空");
        }
        if (order.getDeliveryBuilding() == null || order.getDeliveryBuilding().isBlank()) {
            throw new RuntimeException("楼栋不能为空");
        }
        order.setPublisherId(publisherId);
        order.setCourierId(null);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderNo("EX" + System.currentTimeMillis());
        if (order.getTimeoutAt() == null) {
            order.setTimeoutAt(LocalDateTime.now().plusHours(2));
        }
        return orderRepository.save(order);
    }

    public ExpressOrder update(Long id, ExpressOrder body, Long publisherId) {
        ExpressOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!order.getPublisherId().equals(publisherId)) {
            throw new RuntimeException("只能修改自己发布的订单");
        }
        if (!OrderStatus.PENDING.equals(order.getStatus())) {
            throw new RuntimeException("仅待接单状态允许修改");
        }
        order.setPickupCode(body.getPickupCode());
        order.setPickupAddress(body.getPickupAddress());
        order.setDeliveryBuilding(body.getDeliveryBuilding());
        order.setDeliveryAddress(body.getDeliveryAddress());
        order.setReward(body.getReward());
        order.setTimeoutAt(body.getTimeoutAt());
        return orderRepository.save(order);
    }

    public ExpressOrder cancel(Long id, Long publisherId) {
        ExpressOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!order.getPublisherId().equals(publisherId)) {
            throw new RuntimeException("只能取消自己发布的订单");
        }
        if (!OrderStatus.PENDING.equals(order.getStatus())) {
            throw new RuntimeException("仅待接单状态可直接取消，其他状态请走申诉");
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledReason("发布者取消");
        return orderRepository.save(order);
    }

    public List<ExpressOrder> myPublished(Long publisherId) {
        return orderRepository.findByPublisherIdOrderByIdDesc(publisherId);
    }
}