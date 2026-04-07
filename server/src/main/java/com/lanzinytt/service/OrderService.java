package com.lanzinytt.service;

import com.lanzinytt.dto.OrderQueryDTO;
import com.lanzinytt.entity.Order;
import com.lanzinytt.vo.PageVO;

public interface OrderService {

    void insert(Order order);

    Order query(Long id);

    void update(Order order);

    void delete(Long id);

    PageVO<Order> pageQuery(OrderQueryDTO orderQueryDTO);
}
