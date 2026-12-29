package com.example.cpp.service;

/**
 * 韩佳兵
 * 分页查询待接单，支持按楼栋筛选，模糊匹配
 * 接单业务校验：不能接自己的单、活跃订单上限5单（申诉中的订单不计入活跃）、一单只能被一人接
 * @version 1.2
 */
import com.example.cpp.common.OrderStatus;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.entity.SysUser;
import com.example.cpp.repository.ExpressOrderRepository;
import com.example.cpp.repository.SysUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderGrabService {

    /** 接单者同时进行中的活跃订单上限 */
    private static final int MAX_ACTIVE_ORDERS = 5;

    private final ExpressOrderRepository orderRepository;
    private final SysUserRepository userRepository;

    public OrderGrabService(ExpressOrderRepository orderRepository,
                           SysUserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    public Page<ExpressOrder> pending(String building, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        String buildingParam = (building == null || building.isBlank()) ? null : building;
        Page<ExpressOrder> result = orderRepository.searchAll(OrderStatus.PENDING, buildingParam, pageable);
        enrich(result.getContent());
        return result;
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

        // 活跃订单 = 已接单/已取件 且 该订单没有待审核申诉（申诉中的订单已释放给接单者）
        long active = orderRepository.countActiveNotAppealed(
                courierId,
                List.of(OrderStatus.ACCEPTED, OrderStatus.PICKED));
        if (active >= MAX_ACTIVE_ORDERS) {
            throw new RuntimeException("最多同时接 " + MAX_ACTIVE_ORDERS + " 单进行中的订单，当前已达上限");
        }

        int rows = orderRepository.grabOrder(orderId, courierId);
        if (rows == 0) {
            throw new RuntimeException("手慢了，订单已被他人接走");
        }
        ExpressOrder saved = orderRepository.findById(orderId).orElseThrow();
        // 拼装发布者展示字段（接单页需要看到发布者姓名电话）
        if (saved.getPublisherId() != null) {
            userRepository.findById(saved.getPublisherId()).ifPresent(u -> {
                saved.setPublisherName(u.getNickname() != null ? u.getNickname() : u.getUsername());
                saved.setPublisherPhone(u.getPhone());
            });
        }
        return saved;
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
