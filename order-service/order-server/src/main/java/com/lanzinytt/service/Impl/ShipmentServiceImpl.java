package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanzinytt.dto.ShipmentQueryDTO;
import com.lanzinytt.entity.Shipment;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.ShipmentMapper;
import com.lanzinytt.mapper.OrderMapper;
import com.lanzinytt.service.ShipmentService;
import com.lanzinytt.vo.PageVO;

import com.lanzinytt.annotation.CacheOperation;
import com.lanzinytt.annotation.CacheOperation.OperationType;

@Service
public class ShipmentServiceImpl implements ShipmentService {

    @Autowired
    private ShipmentMapper shipmentMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Override
    @CacheOperation(
        type = OperationType.INSERT,
        keyPrefix = "shipment:",
        useSpEl = false,
        expire = 1800
    )
    public void insert(Shipment shipment) {
        if (shipment.getOrderId() == null) {
            throw new BaseException("订单ID不能为空");
        }
        if (orderMapper.selectById(shipment.getOrderId()) == null) {
            throw new BaseException("订单不存在");
        }
        if (shipmentMapper.insert(shipment) <= 0) {
            throw new BaseException("插入物流信息失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "shipment:",
        keySpEl = "#id",
        useSpEl = true,
        expire = 1800
    )
    public Shipment query(Long id) {
        Shipment shipment = shipmentMapper.selectById(id);
        if (shipment == null) {
            throw new BaseException("物流信息不存在");
        }
        return shipment;
    }

    @Override
    @CacheOperation(
        type = OperationType.UPDATE,
        keyPrefix = "shipment:",
        useSpEl = false
    )
    public void update(Shipment shipment) {
        if (shipment.getId() == null) {
            throw new BaseException("物流ID不能为空");
        }
        if (shipmentMapper.updateById(shipment) <= 0) {
            throw new BaseException("更新物流信息失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.DELETE,
        keyPrefix = "shipment:",
        useSpEl = false
    )
    public void delete(Long id) {
        query(id);
        if (shipmentMapper.deleteById(id) <= 0) {
            throw new BaseException("删除物流信息失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "shipment:page:",
        keySpEl = "#shipmentQueryDTO.toString()",
        useSpEl = true,
        expire = 120
    )
    public PageVO<Shipment> pageQuery(ShipmentQueryDTO shipmentQueryDTO) {
        long pageNum = shipmentQueryDTO.getPage() == null || shipmentQueryDTO.getPage() < 1 ? 1L : shipmentQueryDTO.getPage();
        long pageSize = shipmentQueryDTO.getPageSize() == null || shipmentQueryDTO.getPageSize() < 1 ? 10L : shipmentQueryDTO.getPageSize();

        LambdaQueryWrapper<Shipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(shipmentQueryDTO.getOrderId() != null, Shipment::getOrderId, shipmentQueryDTO.getOrderId())
                .eq(shipmentQueryDTO.getStatus() != null, Shipment::getStatus, shipmentQueryDTO.getStatus())
                .orderByDesc(Shipment::getUpdateTime);

        Page<Shipment> page = shipmentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        long total = page.getTotal();
        long totalPages = (total + pageSize - 1) / pageSize;

        return PageVO.<Shipment>builder()
                .page(pageNum)
                .pageSize(pageSize)
                .total(total)
                .totalPages(totalPages)
                .list(page.getRecords())
                .build();
    }
}
