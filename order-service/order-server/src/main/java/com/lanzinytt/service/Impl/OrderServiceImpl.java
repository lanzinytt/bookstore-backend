package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanzinytt.dto.OrderQueryDTO;
import com.lanzinytt.entity.Order;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.feign.AccountFeignClient;
import com.lanzinytt.mapper.OrderDetailMapper;
import com.lanzinytt.mapper.OrderMapper;
import com.lanzinytt.mapper.ShipmentMapper;
import com.lanzinytt.service.OrderService;
import com.lanzinytt.vo.PageVO;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private ShipmentMapper shipmentMapper;

    @Autowired
    private AccountFeignClient accountFeignClient;

    @Override
    public void insert(Order order) {
        if (order.getCustomerId() == null) {
            throw new BaseException("客户ID不能为空");
        }
        // 通过 Feign 客户端调用用户服务验证客户是否存在
        try {
            accountFeignClient.queryAccount(order.getCustomerId());
        } catch (Exception e) {
            throw new BaseException("客户不存在");
        }
        if (orderMapper.insert(order) <= 0) {
            throw new BaseException("插入订单失败");
        }
    }

    @Override
    public Order query(Long id) {
        Order order=orderMapper.selectById(id);
        if(order==null){
            throw new BaseException("订单不存在");
        }
        return order;
    }

    @Override
    public void update(Order order) {
        if (order.getId() == null) {
            throw new BaseException("订单ID不能为空");
        }
        if (orderMapper.updateById(order) <= 0) {
            throw new BaseException("更新订单失败");
        }
    }

    @Override
    public void delete(Long id) {
        query(id);
        // 删除订单前，级联删除相关的订单详情和物流信息
        orderDetailMapper.deleteByOrderId(id);
        shipmentMapper.deleteByOrderId(id);
        if (orderMapper.deleteById(id) <= 0) {
            throw new BaseException("删除订单失败");
        }
    }

    @Override
    public PageVO<Order> pageQuery(OrderQueryDTO orderQueryDTO) {
        long pageNum = orderQueryDTO.getPage() == null || orderQueryDTO.getPage() < 1 ? 1L : orderQueryDTO.getPage();
        long pageSize = orderQueryDTO.getPageSize() == null || orderQueryDTO.getPageSize() < 1 ? 10L : orderQueryDTO.getPageSize();

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(orderQueryDTO.getCustomerId() != null, Order::getCustomerId, orderQueryDTO.getCustomerId())
                .eq(orderQueryDTO.getStatus() != null, Order::getStatus, orderQueryDTO.getStatus())
                .orderByDesc(Order::getUpdateTime);

        Page<Order> page = orderMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        long total = page.getTotal();
        long totalPages = pageSize == 0 ? 0 : (total + pageSize - 1) / pageSize;

        return PageVO.<Order>builder()
                .page(pageNum)
                .pageSize(pageSize)
                .total(total)
                .totalPages(totalPages)
                .list(page.getRecords())
                .build();
    }
}
