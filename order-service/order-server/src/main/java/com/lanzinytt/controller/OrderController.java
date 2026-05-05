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
import com.lanzinytt.dto.OrderQueryDTO;
import com.lanzinytt.dto.OrderSubmitDTO;
import com.lanzinytt.entity.Order;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.OrderService;
import com.lanzinytt.vo.OrderSubmitVO;
import com.lanzinytt.vo.OrderWithDetailAndShipmentVO;
import com.lanzinytt.vo.PageVO;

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

    @GetMapping("/query/{id}")
    @Operation(summary = "根据订单ID查询", description = "")
    public Result<Order> query(@PathVariable("id") Long id) {
        log.info("查询订单:{}", id);
        Order order = orderService.query(id);
        validateCustomerAccess(order.getCustomerId());
        return Result.success(order);
    }

    @GetMapping("/queryWithDetailAndShipment/{id}")
    @Operation(summary = "查询订单聚合详情", description = "返回订单、订单商品和物流信息")
    public Result<OrderWithDetailAndShipmentVO> queryWithDetailAndShipment(@PathVariable("id") Long id) {
        log.info("查询订单聚合详情:{}", id);
        OrderWithDetailAndShipmentVO detail = orderService.queryOrderWithDetailAndShipment(id);
        validateCustomerAccess(detail.getCustomerId());
        return Result.success(detail);
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/update")
    @Operation(summary = "更新订单", description = "")
    public Result<Void> update(@RequestBody Order order) {
        log.info("更新订单:{}", order);
        orderService.update(order);
        return Result.success();
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/delete/{id}")
    @Operation(summary = "删除订单", description = "")
    public Result<Void> delete(@PathVariable("id") Long id) {
        log.info("删除订单:{}", id);
        orderService.delete(id);
        return Result.success();
    }

    @PostMapping("/page")
    @Operation(summary = "订单分页查询", description = "")
    public Result<PageVO<Order>> page(@RequestBody OrderQueryDTO orderQueryDTO) {
        log.info("订单分页查询:{}", orderQueryDTO);
        
        // 验证权限并获取允许查询的customerId
        Long allowedCustomerId = validateCustomerAccess(orderQueryDTO.getCustomerId());
        orderQueryDTO.setCustomerId(allowedCustomerId);
        
        PageVO<Order> pageVO = orderService.pageQuery(orderQueryDTO);
        return Result.success(pageVO);
    }

    /**
     * 提交订单
     * POST /order/submit
     * 
     * 功能说明：
     * - 接收前端提交的订单数据
     * - 验证客户信息和订单项目
     * - 创建订单记录和订单详情
     * - 调用产品服务更新库存
     * - 使用SEATA AT模式确保分布式事务一致性
     * 
     * @param orderSubmitDTO 订单提交DTO
     * @return 订单创建结果（包含订单ID）
     */
    @PostMapping("/submit")
    @Operation(summary = "提交订单", description = "创建新订单，包括库存同步和分布式事务管理")
    public Result<OrderSubmitVO> submit(@RequestBody OrderSubmitDTO orderSubmitDTO) {
        log.info("提交订单：{}", orderSubmitDTO);
        
        try {
            //TODO : 订单提交功能开发中，暂时使用探针版本以便调试和性能分析
            OrderSubmitVO result = orderService.createOrder(orderSubmitDTO);
            // OrderSubmitVO result = orderService.createOrderProbe(orderSubmitDTO);
            log.info("订单提交成功，订单ID：{}", result.getOrderId());
            return Result.success(result);
        } catch (BaseException e) {
            log.warn("订单提交失败：{}", e.getMessage());
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("订单提交异常", e);
            return Result.error("订单提交失败，请稍后重试");
        }
    }
    
    /**
     * 验证用户是否有权限查看指定customer的数据
     * @param targetCustomerId 目标customer ID（null表示查询自己）
     * @throws BaseException 无权限时抛出异常
     */
    private Long validateCustomerAccess(Long targetCustomerId) {
        Integer role = BaseContext.getCurrentRole();
        Long currentUserId = BaseContext.getCurrentId();
        
        // 管理员可以访问任何customer的数据
        if (role != null && role >= RoleConstant.ADMIN) {
            return targetCustomerId;
        }
        
        // 普通用户只能访问自己的数据
        if (targetCustomerId == null || targetCustomerId.equals(currentUserId)) {
            return currentUserId;
        }
        
        log.warn("用户 {} 尝试访问其他用户 {} 的数据", currentUserId, targetCustomerId);
        throw new BaseException("无权限访问其他用户的数据");
    }
}