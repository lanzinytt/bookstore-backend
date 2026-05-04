package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lanzinytt.entity.OrderDetail;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.OrderDetailMapper;
import com.lanzinytt.mapper.OrderMapper;
import com.lanzinytt.service.OrderDetailService;
import com.lanzinytt.feign.ProductFeignClient;

import com.lanzinytt.annotation.CacheOperation;
import com.lanzinytt.annotation.CacheOperation.OperationType;

@Service
public class OrderDetailServiceImpl implements OrderDetailService {

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ProductFeignClient productFeignClient;

    @Override
    @CacheOperation(
        type = OperationType.INSERT,
        keyPrefix = "orderdetail:",
        useSpEl = false,
        expire = 1800
    )
    public void insert(OrderDetail orderDetail) {
        if (orderDetail.getOrderId() == null) {
            throw new BaseException("订单ID不能为空");
        }
        if (orderDetail.getBookId() == null) {
            throw new BaseException("图书ID不能为空");
        }
        if (orderMapper.selectById(orderDetail.getOrderId()) == null) {
            throw new BaseException("订单不存在");
        }
        // 通过 Feign 客户端调用产品服务验证图书是否存在
        try {
            productFeignClient.queryBook(orderDetail.getBookId());
        } catch (Exception e) {
            throw new BaseException("图书不存在");
        }
        if (orderDetailMapper.insert(orderDetail) <= 0) {
            throw new BaseException("插入订单详情失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "orderdetail:",
        keySpEl = "#id",
        useSpEl = true,
        expire = 1800
    )
    public OrderDetail query(Long id) {
        OrderDetail orderDetail=orderDetailMapper.selectById(id);
        if(orderDetail==null){
            throw new BaseException("订单详情不存在");
        }
        return orderDetail;
    }

    @Override
    @CacheOperation(
        type = OperationType.UPDATE,
        keyPrefix = "orderdetail:",
        useSpEl = false
    )
    public void update(OrderDetail orderDetail) {
        if (orderDetail.getId() == null) {
            throw new BaseException("订单详情ID不能为空");
        }
        if (orderDetailMapper.updateById(orderDetail) <= 0) {
            throw new BaseException("更新订单详情失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.DELETE,
        keyPrefix = "orderdetail:",
        useSpEl = false
    )
    public void delete(Long id) {
        query(id);
        if (orderDetailMapper.deleteById(id) <= 0) {
            throw new BaseException("删除订单详情失败");
        }
    }

}
