package com.lanzinytt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.entity.Order;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/order")
@Slf4j
@Tag(name = "订单管理")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/insert")
    @Operation(summary = "插入订单", description = "")
    public Result<Void> insert(@RequestBody Order order) {
        log.info("插入订单:{}", order);
        orderService.insert(order);
        return Result.success();
    }
}
