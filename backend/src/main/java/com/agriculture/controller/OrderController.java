package com.agriculture.controller;

import com.agriculture.common.Result;
import com.agriculture.dto.CreateOrderRequest;
import com.agriculture.entity.PreOrder;
import com.agriculture.enums.OrderStatus;
import com.agriculture.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public Result<PreOrder> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        try {
            PreOrder order = orderService.createOrder(request);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<PreOrder> getOrder(@PathVariable String id) {
        PreOrder order = orderService.getOrder(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    @GetMapping
    public Result<List<PreOrder>> getAllOrders() {
        return Result.success(orderService.getAllOrders());
    }

    @GetMapping("/status/{status}")
    public Result<List<PreOrder>> getOrdersByStatus(@PathVariable OrderStatus status) {
        return Result.success(orderService.getOrdersByStatus(status));
    }

    @PutMapping("/{id}/status")
    public Result<PreOrder> updateStatus(@PathVariable String id,
                                          @RequestParam OrderStatus status,
                                          @RequestParam(defaultValue = "SYSTEM") String operator) {
        try {
            PreOrder order = orderService.updateOrderStatus(id, status, operator);
            if (order == null) {
                return Result.error("订单不存在");
            }
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public Result<PreOrder> cancelOrder(@PathVariable String id,
                                         @RequestParam(defaultValue = "SYSTEM") String operator) {
        try {
            PreOrder order = orderService.cancelOrder(id, operator);
            if (order == null) {
                return Result.error("订单不存在");
            }
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
