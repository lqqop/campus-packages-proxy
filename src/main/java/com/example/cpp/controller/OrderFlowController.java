package com.example.cpp.controller;

import com.example.cpp.common.Result;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.service.OrderFlowService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderFlowController {

    private final OrderFlowService service;

    public OrderFlowController(OrderFlowService service) {
        this.service = service;
    }

    @GetMapping("/my-grabbed")
    public Result<Page<ExpressOrder>> myGrabbed(@RequestHeader("X-User-Id") Long courierId,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return Result.ok(service.myGrabbed(courierId, page, size));
    }

    @PutMapping("/{id}/pickup")
    public Result<ExpressOrder> pickup(@PathVariable Long id, @RequestHeader("X-User-Id") Long courierId) {
        return Result.ok(service.pickup(id, courierId));
    }

    @PutMapping("/{id}/deliver")
    public Result<ExpressOrder> deliver(@PathVariable Long id, @RequestHeader("X-User-Id") Long courierId) {
        return Result.ok(service.deliver(id, courierId));
    }

    @PutMapping("/{id}/finish")
    public Result<ExpressOrder> finish(@PathVariable Long id, @RequestHeader("X-User-Id") Long publisherId) {
        return Result.ok(service.finish(id, publisherId));
    }
}