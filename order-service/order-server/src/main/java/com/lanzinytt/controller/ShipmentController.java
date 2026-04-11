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
import com.lanzinytt.dto.ShipmentQueryDTO;
import com.lanzinytt.entity.Shipment;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.ShipmentService;
import com.lanzinytt.vo.PageVO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@AdminOnly(RoleConstant.ADMIN)
@RestController
@RequestMapping("/shipment")
@Slf4j
@Tag(name = "物流管理")
public class ShipmentController {

    @Autowired
    private ShipmentService shipmentService;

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
        return Result.success(shipmentService.query(id));
    }

    @PostMapping("/update")
    @Operation(summary = "更新物流信息", description = "")
    public Result<Void> update(@RequestBody Shipment shipment) {
        log.info("更新物流信息:{}", shipment);
        shipmentService.update(shipment);
        return Result.success();
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除物流信息", description = "")
    public Result<Void> delete(@PathVariable("id") Long id) {
        log.info("删除物流信息:{}", id);
        shipmentService.delete(id);
        return Result.success();
    }

    @PostMapping("/page")
    @Operation(summary = "物流分页查询", description = "")
    public Result<PageVO<Shipment>> page(@RequestBody ShipmentQueryDTO shipmentQueryDTO) {
        log.info("物流分页查询:{}", shipmentQueryDTO);
        PageVO<Shipment> pageVO = shipmentService.pageQuery(shipmentQueryDTO);
        return Result.success(pageVO);
    }
}
