package com.lanzinytt.service;

import com.lanzinytt.entity.OrderDetail;

public interface OrderDetailService {

    void insert(OrderDetail orderDetail);

    OrderDetail query(Long id);

    void update(OrderDetail orderDetail);

    void delete(Long id);
}
