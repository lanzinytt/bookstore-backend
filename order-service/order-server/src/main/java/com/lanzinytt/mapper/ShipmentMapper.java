package com.lanzinytt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanzinytt.entity.Shipment;

public interface ShipmentMapper extends BaseMapper<Shipment> {
    /**
     * 删除指定订单ID的物流信息
     * @param orderId 订单ID
     * @return 删除行数
     */
    int deleteByOrderId(Long orderId);
}
