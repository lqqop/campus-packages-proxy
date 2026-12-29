package com.example.cpp.service;

import com.example.cpp.common.OrderStatus;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.entity.SysUser;
import com.example.cpp.repository.ExpressOrderRepository;
import com.example.cpp.repository.SysUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Arrays;
import java.util.Map;

@Service
public class OrderPublishService {

    private final ExpressOrderRepository orderRepository;
    private final SysUserRepository userRepository;

    private static final List<String> UNFINISHED_STATUSES = Arrays.asList(
            OrderStatus.PENDING, OrderStatus.ACCEPTED, OrderStatus.PICKED, OrderStatus.DELIVERED
    );

    public OrderPublishService(ExpressOrderRepository orderRepository,
                               SysUserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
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
        validateReward(order.getReward());
        checkAvailableBalance(publisherId, order.getReward(), null);
        order.setPublisherId(publisherId);
        order.setCourierId(null);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderNo("EX" + System.currentTimeMillis());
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
        validateReward(body.getReward());
        checkAvailableBalance(publisherId, body.getReward(), id);
        order.setPickupCode(body.getPickupCode());
        order.setPickupAddress(body.getPickupAddress());
        order.setDeliveryBuilding(body.getDeliveryBuilding());
        order.setDeliveryAddress(body.getDeliveryAddress());
        order.setReward(body.getReward());
        return orderRepository.save(order);
    }

    private void validateReward(BigDecimal reward) {
        if (reward == null) {
            throw new RuntimeException("赏金不能为空");
        }
        if (reward.scale() > 2) {
            throw new RuntimeException("赏金最多保留两位小数");
        }
        if (reward.compareTo(new BigDecimal("3")) < 0) {
            throw new RuntimeException("赏金不能低于3元");
        }
    }

    /**
     * 虚拟金额冻结校验：可用余额 = 总余额 - 该用户所有未完成订单的 reward 总和
     * @param publisherId 用户ID
     * @param newReward 本次订单的 reward
     * @param excludeOrderId 修改订单时排除自己（发新单传 null）
     */
    private void checkAvailableBalance(Long publisherId, BigDecimal newReward, Long excludeOrderId) {
        SysUser publisher = userRepository.findById(publisherId)
                .orElseThrow(() -> new RuntimeException("发布用户不存在"));
        BigDecimal frozen = orderRepository.sumRewardByPublisherIdAndStatusIn(publisherId, UNFINISHED_STATUSES);
        // 修改订单时，旧 reward 已计入 frozen，需减去
        if (excludeOrderId != null) {
            ExpressOrder old = orderRepository.findById(excludeOrderId).orElse(null);
            if (old != null && old.getReward() != null) {
                frozen = frozen.subtract(old.getReward());
            }
        }
        BigDecimal available = publisher.getBalance().subtract(frozen);
        if (available.compareTo(newReward) < 0) {
            throw new RuntimeException("可用余额不足（已被未完成订单占用 " + frozen + " 元），请先充值或等待订单完成");
        }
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
        return orderRepository.save(order);
    }

    public Page<ExpressOrder> myPublished(Long publisherId, int page, int size) {
        Page<ExpressOrder> result = orderRepository.findByPublisherIdOrderByIdDesc(publisherId, PageRequest.of(page, size));
        enrich(result.getContent());
        return result;
    }

    /** 拼装订单展示字段（发布者/接单者姓名与电话），批量加载用户避免 N+1 */
    private void enrich(List<ExpressOrder> orders) {
        if (orders == null || orders.isEmpty()) return;
        Map<Long, SysUser> cache = new HashMap<>();
        for (ExpressOrder o : orders) {
            if (o.getPublisherId() != null) cache.putIfAbsent(o.getPublisherId(), null);
            if (o.getCourierId() != null) cache.putIfAbsent(o.getCourierId(), null);
        }
        cache.keySet().forEach(uid -> cache.put(uid, userRepository.findById(uid).orElse(null)));
        for (ExpressOrder o : orders) {
            SysUser publisher = o.getPublisherId() == null ? null : cache.get(o.getPublisherId());
            if (publisher != null) {
                o.setPublisherName(publisher.getNickname() != null ? publisher.getNickname() : publisher.getUsername());
                o.setPublisherPhone(publisher.getPhone());
            }
            SysUser courier = o.getCourierId() == null ? null : cache.get(o.getCourierId());
            if (courier != null) {
                o.setCourierName(courier.getNickname() != null ? courier.getNickname() : courier.getUsername());
                o.setCourierPhone(courier.getPhone());
            }
        }
    }
}