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
import com.lanzinytt.context.BaseContext;
import com.lanzinytt.entity.OrderDetail;
import com.lanzinytt.entity.Order;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.OrderDetailService;
import com.lanzinytt.service.OrderService;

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
    
    @Autowired
    private OrderService orderService;

    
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
        OrderDetail orderDetail = orderDetailService.query(id);
        
        Order order = orderService.query(orderDetail.getOrderId());
        validateCustomerAccess(order.getCustomerId());
        
        return Result.success(orderDetail);
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/update")
    @Operation(summary = "更新订单详情", description = "")
    public Result<Void> update(@RequestBody OrderDetail orderDetail) {
        log.info("更新订单详情:{}", orderDetail);
        orderDetailService.update(orderDetail);
        return Result.success();
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/delete/{id}")
    @Operation(summary = "删除订单详情", description = "")
    public Result<Void> delete(@PathVariable("id") Long id) {
        log.info("删除订单详情:{}", id);
        orderDetailService.delete(id);
        return Result.success();
    }
    
    /**
     * 验证用户是否有权限查看指定customer的数据
     * @param targetCustomerId 目标customer ID
     * @throws BaseException 无权限时抛出异常
     */
    private void validateCustomerAccess(Long targetCustomerId) {
        Integer role = BaseContext.getCurrentRole();
        Long currentUserId = BaseContext.getCurrentId();
        
        // 管理员可以访问任何customer的数据
        if (role != null && role >= RoleConstant.ADMIN) {
            return;
        }
        
        // 普通用户只能访问自己的数据
        if (targetCustomerId == null || !targetCustomerId.equals(currentUserId)) {
            log.warn("用户 {} 尝试访问其他用户 {} 的数据", currentUserId, targetCustomerId);
            throw new BaseException("无权限访问其他用户的数据");
        }
    }
}
