package com.example.cpp.service;

import com.example.cpp.common.OrderStatus;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.repository.ExpressOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderFlowService {

    private final ExpressOrderRepository orderRepository;
    private final WalletService walletService;

    public OrderFlowService(ExpressOrderRepository orderRepository, WalletService walletService) {
        this.orderRepository = orderRepository;
        this.walletService = walletService;
    }

    public List<ExpressOrder> myGrabbed(Long courierId) {
        return orderRepository.findByCourierIdOrderByIdDesc(courierId);
    }

    @Transactional
    public ExpressOrder pickup(Long orderId, Long courierId) {
        ExpressOrder order = get(orderId);
        assertCourier(order, courierId);
        assertStatus(order, OrderStatus.ACCEPTED);
        order.setStatus(OrderStatus.PICKED);
        return orderRepository.save(order);
    }

    @Transactional
    public ExpressOrder deliver(Long orderId, Long courierId) {
        ExpressOrder order = get(orderId);
        assertCourier(order, courierId);
        assertStatus(order, OrderStatus.PICKED);
        order.setStatus(OrderStatus.DELIVERED);
        return orderRepository.save(order);
    }

    @Transactional
    public ExpressOrder finish(Long orderId, Long publisherId) {
        ExpressOrder order = get(orderId);
        if (!order.getPublisherId().equals(publisherId)) {
            throw new RuntimeException("仅发单人可确认完成");
        }
        assertStatus(order, OrderStatus.DELIVERED);
        order.setStatus(OrderStatus.FINISHED);
        orderRepository.save(order);

        walletService.creditOnFinish(order.getCourierId(), order.getId(), order.getReward());
        return order;
    }

    private ExpressOrder get(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new RuntimeException("订单不存在"));
    }

    private void assertCourier(ExpressOrder order, Long courierId) {
        if (order.getCourierId() == null || !order.getCourierId().equals(courierId)) {
            throw new RuntimeException("仅接单者可操作该订单");
        }
    }

    private void assertStatus(ExpressOrder order, String expected) {
        if (!expected.equals(order.getStatus())) {
            throw new RuntimeException("当前状态[" + order.getStatus() + "]不允许该操作");
        }
    }
}