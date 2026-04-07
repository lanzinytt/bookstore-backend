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

    @Override
    public OrderDetail query(Long id) {
        OrderDetail orderDetail=orderDetailMapper.selectById(id);
        if(orderDetail==null){
            throw new BaseException("订单详情不存在");
        }
        return orderDetail;
    }

    @Override
    public void update(OrderDetail orderDetail) {
        if (orderDetail.getId() == null) {
            throw new BaseException("订单详情ID不能为空");
        }
        if (orderDetailMapper.updateById(orderDetail) <= 0) {
            throw new BaseException("更新订单详情失败");
        }
    }

    @Override
    public void delete(Long id) {
        query(id);
        if (orderDetailMapper.deleteById(id) <= 0) {
            throw new BaseException("删除订单详情失败");
        }
    }

}
