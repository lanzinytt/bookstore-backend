package com.lanzinytt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.entity.OrderDetail;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.OrderDetailService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/order-detail")
@Slf4j
@Tag(name = "订单详情管理")
public class OrderDetailController {

    @Autowired
    private OrderDetailService orderDetailService;

    @PostMapping("/insert")
    @Operation(summary = "插入订单详情", description = "")
    public Result<Void> insert(@RequestBody OrderDetail orderDetail) {
        log.info("插入订单详情:{}", orderDetail);
        orderDetailService.insert(orderDetail);
        return Result.success();
    }
}
