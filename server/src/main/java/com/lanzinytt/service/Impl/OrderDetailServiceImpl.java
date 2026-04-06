package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lanzinytt.entity.OrderDetail;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.OrderDetailMapper;
import com.lanzinytt.service.OrderDetailService;

@Service
public class OrderDetailServiceImpl implements OrderDetailService {

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Override
    public void insert(OrderDetail orderDetail) {
        if (orderDetailMapper.insert(orderDetail) <= 0) {
            throw new BaseException("插入订单详情失败");
        }
    }
}
