package com.example.cpp.controller;

import com.example.cpp.common.Result;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.service.OrderPublishService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderPublishController {

    private final OrderPublishService service;

    public OrderPublishController(OrderPublishService service) {
        this.service = service;
    }

    @PostMapping
    public Result<ExpressOrder> publish(@RequestBody ExpressOrder order,
                                        @RequestHeader("X-User-Id") Long userId) {
        return Result.ok(service.publish(order, userId));
    }

    @PutMapping("/{id}")
    public Result<ExpressOrder> update(@PathVariable Long id,
                                       @RequestBody ExpressOrder order,
                                       @RequestHeader("X-User-Id") Long userId) {
        return Result.ok(service.update(id, order, userId));
    }

    @PutMapping("/{id}/cancel")
    public Result<ExpressOrder> cancel(@PathVariable Long id,
                                       @RequestHeader("X-User-Id") Long userId) {
        return Result.ok(service.cancel(id, userId));
    }

    @GetMapping("/my-published")
    public Result<Page<ExpressOrder>> myPublished(@RequestHeader("X-User-Id") Long userId,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return Result.ok(service.myPublished(userId, page, size));
    }
}