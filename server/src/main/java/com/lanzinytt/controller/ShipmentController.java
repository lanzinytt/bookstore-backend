package com.lanzinytt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.entity.Shipment;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.ShipmentService;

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

    @PostMapping("/insert")
    @Operation(summary = "插入物流信息", description = "")
    public Result<Void> insert(@RequestBody Shipment shipment) {
        log.info("插入物流信息:{}", shipment);
        shipmentService.insert(shipment);
        return Result.success();
    }
}
