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

    public BigDecimal balance(Long userId) {
        return userRepository.findById(userId)
                .map(SysUser::getBalance).orElse(BigDecimal.ZERO);
    }

    public Page<WalletLog> logs(Long userId, int page, int size) {
        return walletLogRepository.findByUserIdOrderByIdDesc(userId, PageRequest.of(page, size));
    }
}