package com.lanzinytt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanzinytt.entity.OrderDetail;

public interface OrderDetailMapper extends BaseMapper<OrderDetail> {
    /**
     * 将指定图书ID的所有订单详情的bookId设为NULL
     * @param bookId 图书ID
     * @return 更新行数
     */
    int setNullBookIdByBookId(Long bookId);
    
    /**
     * 删除指定订单ID的所有订单详情
     * @param orderId 订单ID
     * @return 删除行数
     */
    int deleteByOrderId(Long orderId);
}
