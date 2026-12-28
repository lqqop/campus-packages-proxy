package com.example.cpp.controller;

/**
 * 韩佳兵
 * 接收前端 HTTP 请求，转发给 OrderGrabService，统一返回 Result
 * @version 1.0
 */
import com.example.cpp.common.Result;
import com.example.cpp.entity.ExpressOrder;
import com.example.cpp.service.OrderGrabService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderGrabController {

    private final OrderGrabService service;

    public OrderGrabController(OrderGrabService service) {
        this.service = service;
    }

    @GetMapping("/pending")
    public Result<Page<ExpressOrder>> pending(@RequestParam(required = false) String building,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return Result.ok(service.pending(building, page, size));
    }

    @PutMapping("/{id}/grab")
    public Result<ExpressOrder> grab(@PathVariable Long id,
                                     @RequestHeader("X-User-Id") Long courierId) {
        return Result.ok(service.grab(id, courierId));
    }
}
