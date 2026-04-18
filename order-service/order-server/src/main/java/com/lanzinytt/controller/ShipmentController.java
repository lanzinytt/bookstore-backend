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
import com.lanzinytt.dto.ShipmentQueryDTO;
import com.lanzinytt.entity.Shipment;
import com.lanzinytt.entity.Order;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.ShipmentService;
import com.lanzinytt.service.OrderService;
import com.lanzinytt.vo.PageVO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/shipment")
@Slf4j
@Tag(name = "物流管理")
public class ShipmentController {

    @Autowired
    private ShipmentService shipmentService;
    
    @Autowired
    private OrderService orderService;

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/insert")
    @Operation(summary = "插入物流信息", description = "")
    public Result<Void> insert(@RequestBody Shipment shipment) {
        log.info("插入物流信息:{}", shipment);
        shipmentService.insert(shipment);
        return Result.success();
    }

    @GetMapping("/query/{id}")
    @Operation(summary = "根据物流ID查询", description = "")
    public Result<Shipment> query(@PathVariable("id") Long id) {
        log.info("查询物流信息:{}", id);
        Shipment shipment = shipmentService.query(id);
        
        Order order = orderService.query(shipment.getOrderId());
        validateCustomerAccess(order.getCustomerId());
        
        return Result.success(shipment);
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/update")
    @Operation(summary = "更新物流信息", description = "")
    public Result<Void> update(@RequestBody Shipment shipment) {
        log.info("更新物流信息:{}", shipment);
        shipmentService.update(shipment);
        return Result.success();
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/delete/{id}")
    @Operation(summary = "删除物流信息", description = "")
    public Result<Void> delete(@PathVariable("id") Long id) {
        log.info("删除物流信息:{}", id);
        shipmentService.delete(id);
        return Result.success();
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/page")
    @Operation(summary = "物流分页查询", description = "")
    public Result<PageVO<Shipment>> page(@RequestBody ShipmentQueryDTO shipmentQueryDTO) {
        log.info("物流分页查询:{}", shipmentQueryDTO);
        PageVO<Shipment> pageVO = shipmentService.pageQuery(shipmentQueryDTO);
        return Result.success(pageVO);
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
