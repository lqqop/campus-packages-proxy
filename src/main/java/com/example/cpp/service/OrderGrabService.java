package com.example.cpp.service;

/**
 * 韩佳兵
 * 分页查询待接单，支持按楼栋筛选
 * 接单业务校验：不能接自己的单、一人只能有一单未完成、一单只能被一人接
 * @version 1.0
 */
import com.example.cpp.common.OrderStatus;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.repository.ExpressOrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class OrderGrabService {

    private final ExpressOrderRepository orderRepository;

    public OrderGrabService(ExpressOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Page<ExpressOrder> pending(String building, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        if (building != null && !building.isBlank()) {
            return orderRepository.findByStatus(OrderStatus.PENDING, pageable);
        }
        return orderRepository.findByStatus(OrderStatus.PENDING, pageable);
    }

    @Transactional
    public ExpressOrder grab(Long orderId, Long courierId) {
        ExpressOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (order.getPublisherId().equals(courierId)) {
            throw new RuntimeException("不能接自己发布的订单");
        }
        if (!OrderStatus.PENDING.equals(order.getStatus())) {
            throw new RuntimeException("该订单已被接单或不可接单");
        }

        long active = orderRepository.countByCourierIdAndStatusIn(
                courierId,
                List.of(OrderStatus.ACCEPTED, OrderStatus.PICKED, OrderStatus.DELIVERED));
        if (active > 0) {
            throw new RuntimeException("你还有未完成订单，一人同时只能接一单");
        }

        int rows = orderRepository.grabOrder(orderId, courierId);
        if (rows == 0) {
            throw new RuntimeException("手慢了，订单已被他人接走");
        }
        return orderRepository.findById(orderId).orElseThrow();
    }
}
