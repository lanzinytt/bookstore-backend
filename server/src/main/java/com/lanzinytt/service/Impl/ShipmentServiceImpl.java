package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lanzinytt.entity.Shipment;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.ShipmentMapper;
import com.lanzinytt.service.ShipmentService;

@Service
public class ShipmentServiceImpl implements ShipmentService {

    @Autowired
    private ShipmentMapper shipmentMapper;

    @Override
    public void insert(Shipment shipment) {
        if (shipmentMapper.insert(shipment) <= 0) {
            throw new BaseException("插入物流信息失败");
        }
    }
}
