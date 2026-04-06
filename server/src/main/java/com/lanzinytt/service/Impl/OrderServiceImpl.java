package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lanzinytt.entity.Order;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.OrderMapper;
import com.lanzinytt.service.OrderService;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public void insert(Order order) {
        if (orderMapper.insert(order) <= 0) {
            throw new BaseException("插入订单失败");
        }
    }
}
