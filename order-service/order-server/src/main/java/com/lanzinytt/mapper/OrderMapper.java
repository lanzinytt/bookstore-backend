package com.lanzinytt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanzinytt.entity.Order;

public interface OrderMapper extends BaseMapper<Order> {
    /**
     * 删除指定客户ID的所有订单
     * @param customerId 客户ID
     * @return 删除行数
     */
    int deleteByCustomerId(Long customerId);
}
