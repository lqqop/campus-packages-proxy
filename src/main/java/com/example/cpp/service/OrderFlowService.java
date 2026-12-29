package com.example.cpp.service;

import com.example.cpp.common.OrderStatus;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.entity.SysUser;
import com.example.cpp.repository.ExpressOrderRepository;
import com.example.cpp.repository.OrderAppealRepository;
import com.example.cpp.repository.SysUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderFlowService {

    private final ExpressOrderRepository orderRepository;
    private final WalletService walletService;
    private final OrderAppealRepository appealRepository;
    private final SysUserRepository userRepository;

    public OrderFlowService(ExpressOrderRepository orderRepository,
                            WalletService walletService,
                            OrderAppealRepository appealRepository,
                            SysUserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.walletService = walletService;
        this.appealRepository = appealRepository;
        this.userRepository = userRepository;
    }

    public Page<ExpressOrder> myGrabbed(Long courierId, int page, int size) {
        Page<ExpressOrder> p = orderRepository.findByCourierIdOrderByIdDesc(courierId, PageRequest.of(page, size));
        enrich(p.getContent());
        return p;
    }

    @Transactional
    public ExpressOrder pickup(Long orderId, Long courierId) {
        ExpressOrder order = get(orderId);
        assertCourier(order, courierId);
        assertStatus(order, OrderStatus.ACCEPTED);
        assertNoPendingAppeal(order);
        order.setStatus(OrderStatus.PICKED);
        return orderRepository.save(order);
    }

    @Transactional
    public ExpressOrder deliver(Long orderId, Long courierId) {
        ExpressOrder order = get(orderId);
        assertCourier(order, courierId);
        assertStatus(order, OrderStatus.PICKED);
        assertNoPendingAppeal(order);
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
        assertNoPendingAppeal(order);
        order.setStatus(OrderStatus.FINISHED);
        orderRepository.save(order);

        // 先从发布者余额扣酬金，再给接单者入账
        walletService.debitOnFinish(order.getPublisherId(), order.getId(), order.getReward());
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

    // 订单有待审核申诉时，禁止流转
    private void assertNoPendingAppeal(ExpressOrder order) {
        long pending = appealRepository.countByOrderIdAndStatus(order.getId(), "待审核");
        if (pending > 0) {
            throw new RuntimeException("该订单有正在审核的申诉，请等待管理员处理或先撤销申诉");
        }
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