package com.example.cpp.controller;

import com.example.cpp.common.Result;
import com.example.cpp.entity.WalletLog;
import com.example.cpp.service.WalletService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService service;

    public WalletController(WalletService service) {
        this.service = service;
    }

    @GetMapping("/balance")
    public Result<BigDecimal> balance(@RequestHeader("X-User-Id") Long userId) {
        return Result.ok(service.balance(userId));
    }

    @GetMapping("/logs")
    public Result<Page<WalletLog>> logs(@RequestHeader("X-User-Id") Long userId,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        return Result.ok(service.logs(userId, page, size));
    }

    @PostMapping("/recharge")
    public Result<BigDecimal> recharge(@RequestHeader("X-User-Id") Long userId,
                                       @RequestBody Map<String, String> body) {
        BigDecimal amount = new BigDecimal(body.get("amount"));
        String remark = body.get("remark");
        BigDecimal after = service.recharge(userId, amount, remark);
        return Result.ok(after);
    }
}