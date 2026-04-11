package com.lanzinytt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.annotation.AdminOnly;
import com.lanzinytt.constant.RoleConstant;
import com.lanzinytt.entity.OrderDetail;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.OrderDetailService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@AdminOnly(RoleConstant.ADMIN)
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

    @GetMapping("/query/{id}")
    @Operation(summary = "根据订单详情ID查询", description = "")
    public Result<OrderDetail> query(@PathVariable("id") Long id) {
        log.info("查询订单详情:{}", id);
        return Result.success(orderDetailService.query(id));
    }

    @PostMapping("/update")
    @Operation(summary = "更新订单详情", description = "")
    public Result<Void> update(@RequestBody OrderDetail orderDetail) {
        log.info("更新订单详情:{}", orderDetail);
        orderDetailService.update(orderDetail);
        return Result.success();
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除订单详情", description = "")
    public Result<Void> delete(@PathVariable("id") Long id) {
        log.info("删除订单详情:{}", id);
        orderDetailService.delete(id);
        return Result.success();
    }

}
