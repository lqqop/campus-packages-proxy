package com.example.cpp.service;

import com.example.cpp.entity.SysUser;
import com.example.cpp.entity.WalletLog;
import com.example.cpp.repository.SysUserRepository;
import com.example.cpp.repository.WalletLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {

    private final SysUserRepository userRepository;
    private final WalletLogRepository walletLogRepository;

    public WalletService(SysUserRepository userRepository, WalletLogRepository walletLogRepository) {
        this.userRepository = userRepository;
        this.walletLogRepository = walletLogRepository;
    }

    @Transactional
    public void creditOnFinish(Long userId, Long orderId, BigDecimal amount) {
        if (userId == null || amount == null) return;
        if (walletLogRepository.existsByUserIdAndOrderIdAndDirection(userId, orderId, "IN")) {
            return;
        }
        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("接单用户不存在"));
        BigDecimal after = user.getBalance().add(amount);
        user.setBalance(after);
        userRepository.save(user);

        WalletLog log = new WalletLog();
        log.setUserId(userId);
        log.setOrderId(orderId);
        log.setDirection("IN");
        log.setAmount(amount);
        log.setBalanceAfter(after);
        log.setRemark("订单完成酬金入账，订单ID=" + orderId);
        walletLogRepository.save(log);
    }

    @Transactional
    public void debitOnFinish(Long publisherId, Long orderId, BigDecimal amount) {
        if (publisherId == null || amount == null) return;
        if (walletLogRepository.existsByUserIdAndOrderIdAndDirection(publisherId, orderId, "OUT")) {
            return;
        }
        SysUser user = userRepository.findById(publisherId)
                .orElseThrow(() -> new RuntimeException("发布用户不存在"));
        if (user.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("余额不足，无法支付订单酬金");
        }
        BigDecimal after = user.getBalance().subtract(amount);
        user.setBalance(after);
        userRepository.save(user);

        WalletLog log = new WalletLog();
        log.setUserId(publisherId);
        log.setOrderId(orderId);
        log.setDirection("OUT");
        log.setAmount(amount);
        log.setBalanceAfter(after);
        log.setRemark("订单完成支付酬金，订单ID=" + orderId);
        walletLogRepository.save(log);
    }

    @Transactional
    public BigDecimal recharge(Long userId, BigDecimal amount, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        if (amount.compareTo(new BigDecimal("200")) > 0) {
            throw new RuntimeException("单笔充值上限200元");
        }
        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        BigDecimal after = user.getBalance().add(amount);
        if (after.compareTo(new BigDecimal("999.99")) > 0) {
            throw new RuntimeException("余额最大为999.99元");
        }
        user.setBalance(after);
        userRepository.save(user);

        WalletLog log = new WalletLog();
        log.setUserId(userId);
        log.setOrderId(null);
        log.setDirection("IN");
        log.setAmount(amount);
        log.setBalanceAfter(after);
        log.setRemark((remark == null || remark.isBlank()) ? "充值" : remark);
        walletLogRepository.save(log);
        return after;
    }

    public BigDecimal balance(Long userId) {
        return userRepository.findById(userId)
                .map(SysUser::getBalance).orElse(BigDecimal.ZERO);
    }

    public Page<WalletLog> logs(Long userId, int page, int size) {
        return walletLogRepository.findByUserIdOrderByIdDesc(userId, PageRequest.of(page, size));
    }
}