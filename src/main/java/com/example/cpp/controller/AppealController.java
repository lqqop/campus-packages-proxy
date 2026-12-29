package com.example.cpp.controller;

import com.example.cpp.common.Result;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.entity.OrderAppeal;
import com.example.cpp.service.AppealService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AppealController {

    private final AppealService service;

    public AppealController(AppealService service) {
        this.service = service;
    }

    @PostMapping("/appeals")
    public Result<OrderAppeal> submit(@RequestBody OrderAppeal appeal,
                                      @RequestHeader("X-User-Id") Long userId) {
        return Result.ok(service.submit(appeal, userId));
    }

    @GetMapping("/appeals")
    public Result<Page<OrderAppeal>> list(@RequestParam(required = false) String status,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestHeader("X-User-Id") Long userId) {
        return Result.ok(service.list(status, page, size, userId));
    }

    @PutMapping("/appeals/{id}/approve")
    public Result<OrderAppeal> approve(@PathVariable Long id,
                                       @RequestParam(required = false) String remark,
                                       @RequestHeader("X-User-Id") Long adminId) {
        return Result.ok(service.approve(id, remark, adminId));
    }

    @PutMapping("/appeals/{id}/reject")
    public Result<OrderAppeal> reject(@PathVariable Long id,
                                      @RequestParam(required = false) String remark,
                                      @RequestHeader("X-User-Id") Long adminId) {
        return Result.ok(service.reject(id, remark, adminId));
    }

    @PutMapping("/appeals/{id}/cancel")
    public Result<OrderAppeal> cancel(@PathVariable Long id,
                                      @RequestHeader("X-User-Id") Long applicantId) {
        return Result.ok(service.cancel(id, applicantId));
    }

    @GetMapping("/orders/search")
    public Result<Page<ExpressOrder>> search(@RequestParam(required = false) String status,
                                             @RequestParam(required = false) String building,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestHeader("X-User-Id") Long userId) {
        return Result.ok(service.search(status, building, page, size, userId));
    }

    @GetMapping("/stats/user/{userId}")
    public Result<Map<String, Object>> stats(@PathVariable Long userId) {
        return Result.ok(service.personalStats(userId));
    }
}