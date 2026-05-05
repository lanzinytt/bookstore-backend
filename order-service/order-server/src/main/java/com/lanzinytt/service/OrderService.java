package com.lanzinytt.service;

import com.lanzinytt.dto.OrderQueryDTO;
import com.lanzinytt.dto.OrderSubmitDTO;
import com.lanzinytt.dto.SeckillOrderSubmitDTO;
import com.lanzinytt.entity.Order;
import com.lanzinytt.vo.OrderWithDetailAndShipmentVO;
import com.lanzinytt.vo.OrderSubmitVO;
import com.lanzinytt.vo.PageVO;

public interface OrderService {

    void insert(Order order);

    Order query(Long id);

    void update(Order order);

    void delete(Long id);

    PageVO<Order> pageQuery(OrderQueryDTO orderQueryDTO);

    OrderWithDetailAndShipmentVO queryOrderWithDetailAndShipment(Long id);

    /**
     * 创建新订单（前端提交订单）
     * 使用SEATA AT模式确保分布式事务一致性
     * @param orderSubmitDTO 订单提交数据
     * @return 包含订单ID和状态的响应VO
     */
    OrderSubmitVO createOrder(OrderSubmitDTO orderSubmitDTO);

    /**
     * 创建新订单（侦察版）
     * 使用手动 Tracing Span 拆分关键阶段，便于在 Zipkin 中定位慢点。
     * 正式使用时可在 Controller 中与 createOrder 互相切换。
     * @param orderSubmitDTO 订单提交数据
     * @return 包含订单ID和状态的响应VO
     */
    OrderSubmitVO createOrderProbe(OrderSubmitDTO orderSubmitDTO);

    OrderSubmitVO createSeckillOrder(SeckillOrderSubmitDTO seckillOrderSubmitDTO);

    void markSeckillOrderFailed(String requestId, Long activityId, Long customerId, String failReason);
}
