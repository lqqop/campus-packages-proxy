package com.example.cpp.controller;

import com.example.cpp.common.Result;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.service.OrderFlowService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderFlowController {

    private final OrderFlowService service;

    public OrderFlowController(OrderFlowService service) {
        this.service = service;
    }

    @GetMapping("/my-grabbed")
    public Result<List<ExpressOrder>> myGrabbed(@RequestHeader("X-User-Id") Long courierId) {
        return Result.ok(service.myGrabbed(courierId));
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