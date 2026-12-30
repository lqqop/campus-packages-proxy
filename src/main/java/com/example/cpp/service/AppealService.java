package com.example.cpp.service;

import com.example.cpp.common.OrderStatus;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.entity.OrderAppeal;
import com.example.cpp.entity.SysUser;
import com.example.cpp.repository.ExpressOrderRepository;
import com.example.cpp.repository.OrderAppealRepository;
import com.example.cpp.repository.SysUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AppealService {

    private final OrderAppealRepository appealRepository;
    private final ExpressOrderRepository orderRepository;
    private final SysUserRepository userRepository;
    private final WalletService walletService;

    public AppealService(OrderAppealRepository appealRepository,
                         ExpressOrderRepository orderRepository,
                         SysUserRepository userRepository,
                         WalletService walletService) {
        this.appealRepository = appealRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.walletService = walletService;
    }

    public OrderAppeal submit(OrderAppeal appeal, Long applicantId) {
        if (appeal.getOrderId() == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        if (appeal.getReason() == null || appeal.getReason().isBlank()) {
            throw new RuntimeException("申诉原因不能为空");
        }
        ExpressOrder order = orderRepository.findById(appeal.getOrderId())
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        // 申诉人必须是本人
        boolean isPublisher = order.getPublisherId() != null && order.getPublisherId().equals(applicantId);
        boolean isCourier = order.getCourierId() != null && order.getCourierId().equals(applicantId);
        if (!isPublisher && !isCourier) {
            throw new RuntimeException("只能对自己相关的订单申诉");
        }
        // 待接单、已接单、已送达状态允许申诉取消
        if (!OrderStatus.PENDING.equals(order.getStatus())
                && !OrderStatus.ACCEPTED.equals(order.getStatus())
                && !OrderStatus.DELIVERED.equals(order.getStatus())) {
            throw new RuntimeException("该订单当前状态不可申诉");
        }
        // 同一订单待审核申诉，不许重复提交
        long pending = appealRepository.countByOrderIdAndStatus(order.getId(), "待审核");
        if (pending > 0) {
            throw new RuntimeException("该订单已有待审核申诉，请等待管理员处理");
        }
        appeal.setApplicantId(applicantId);
        appeal.setStatus("待审核");
        return appealRepository.save(appeal);
    }

    public Page<OrderAppeal> list(String status, int page, int size, Long userId) {
        String role = userRepository.findById(userId)
                .map(u -> u.getRole()).orElse("USER");
        PageRequest p = PageRequest.of(page, size);
        if ("ADMIN".equals(role)) {
            // 管理员看全部申诉
            if (status != null && !status.isBlank()) {
                return appealRepository.findByStatus(status, p);
            }
            return appealRepository.findAll(p);
        }
        // 普通用户只看自己提交的申诉
        return appealRepository.findByApplicantIdOrderByIdDesc(userId, p);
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

        // 已送达状态：接单者已实际完成配送，申诉通过时结算钱包
        if (OrderStatus.DELIVERED.equals(order.getStatus()) && order.getCourierId() != null) {
            walletService.debitOnFinish(order.getPublisherId(), order.getId(), order.getReward());
            walletService.creditOnFinish(order.getCourierId(), order.getId(), order.getReward());
        }
        order.setStatus(OrderStatus.CANCELLED);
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

    // 申诉人本人撤销自己提交的申诉
    @Transactional
    public OrderAppeal cancel(Long appealId, Long applicantId) {
        OrderAppeal appeal = appealRepository.findById(appealId)
                .orElseThrow(() -> new RuntimeException("申诉不存在"));
        if (!appeal.getApplicantId().equals(applicantId)) {
            throw new RuntimeException("只能撤销自己提交的申诉");
        }
        if (!"待审核".equals(appeal.getStatus())) {
            throw new RuntimeException("仅待审核状态的申诉可撤销");
        }
        appeal.setStatus("已撤销");
        appeal.setHandledAt(LocalDateTime.now());
        appeal.setHandleRemark("申诉人自行撤销");
        return appealRepository.save(appeal);
    }

    private void assertAdmin(Long userId) {
        String role = userRepository.findById(userId)
                .map(u -> u.getRole()).orElse("USER");
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("仅管理员可审核");
        }
    }

    public Page<ExpressOrder> search(String status, String building, int page, int size, Long userId) {
        String role = userRepository.findById(userId)
                .map(u -> u.getRole()).orElse("USER");
        PageRequest p = PageRequest.of(page, size);
        String statusParam = (status == null || status.isBlank()) ? null : status;
        String buildingParam = (building == null || building.isBlank()) ? null : building;

        Page<ExpressOrder> result;
        if ("ADMIN".equals(role)) {
            result = orderRepository.searchAll(statusParam, buildingParam, p);
        } else {
            result = orderRepository.searchMine(userId, statusParam, buildingParam, p);
        }
        enrich(result.getContent());
        return result;
    }

    /** 拼装订单展示字段（发布者/接单者姓名与电话），批量加载用户避免 N+1 */
    private void enrich(java.util.List<ExpressOrder> orders) {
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

    public java.util.Map<String, Object> personalStats(Long courierId) {
        long finishedCount = orderRepository.countByCourierIdAndStatus(courierId, OrderStatus.FINISHED);
        java.math.BigDecimal totalIncome = orderRepository.sumFinishedReward(courierId);
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("finishedCount", finishedCount);
        map.put("totalIncome", totalIncome);
        return map;
    }
}