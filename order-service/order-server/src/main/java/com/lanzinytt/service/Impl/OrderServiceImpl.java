package com.lanzinytt.service.Impl;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanzinytt.dto.BookStockUpdateDTO;
import com.lanzinytt.dto.OrderItemDTO;
import com.lanzinytt.dto.OrderQueryDTO;
import com.lanzinytt.dto.OrderSubmitDTO;
import com.lanzinytt.dto.SeckillOrderSubmitDTO;
import com.lanzinytt.entity.Order;
import com.lanzinytt.entity.OrderDetail;
import com.lanzinytt.entity.Shipment;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.feign.AccountFeignClient;
import com.lanzinytt.feign.ProductFeignClient;
import com.lanzinytt.feign.SeckillFeignClient;
import com.lanzinytt.mapper.OrderDetailMapper;
import com.lanzinytt.mapper.OrderMapper;
import com.lanzinytt.mapper.ShipmentMapper;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.OrderService;
import com.lanzinytt.service.ShipmentService;
import com.lanzinytt.vo.OrderSubmitVO;
import com.lanzinytt.vo.OrderWithDetailAndShipmentVO;
import com.lanzinytt.vo.PageVO;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;

import com.lanzinytt.annotation.CacheOperation;
import com.lanzinytt.annotation.CacheOperation.OperationType;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private ShipmentService shipmentService;

    @Autowired
    private ShipmentMapper shipmentMapper;

    @Autowired
    private AccountFeignClient accountFeignClient;

    @Autowired
    private ProductFeignClient productFeignClient;

    @Autowired
    private SeckillFeignClient seckillFeignClient;

    @Autowired
    private Tracer tracer;

    @Override
    @CacheOperation(
        type = OperationType.INSERT,
        keyPrefix = "order:",
        useSpEl = false,
        expire = 1800
    )
    public void insert(Order order) {
        if (order.getCustomerId() == null) {
            throw new BaseException("账户ID不能为空");
        }
        // 通过 Feign 客户端调用用户服务验证账户是否存在
        Result<?> accountResult = accountFeignClient.queryAccount(order.getCustomerId());
        if (accountResult == null || accountResult.getCode() != 1 || accountResult.getData() == null) {
            throw new BaseException("账户不存在");
        }
        if (orderMapper.insert(order) <= 0) {
            throw new BaseException("插入订单失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "order:",
        keySpEl = "#id",
        useSpEl = true,
        expire = 1800
    )
    public Order query(Long id) {
        Order order=orderMapper.selectById(id);
        if(order==null){
            throw new BaseException("订单不存在");
        }
        return order;
    }

    @Override
    @CacheOperation(
        type = OperationType.UPDATE,
        keyPrefix = "order:",
        useSpEl = false
    )
    public void update(Order order) {
        if (order.getId() == null) {
            throw new BaseException("订单ID不能为空");
        }
        if (orderMapper.updateById(order) <= 0) {
            throw new BaseException("更新订单失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.DELETE,
        keyPrefix = "order:",
        useSpEl = false
    )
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
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "order:page:",
        keySpEl = "#orderQueryDTO.toString()",
        useSpEl = true,
        expire = 120
    )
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

            @Override
            public OrderWithDetailAndShipmentVO queryOrderWithDetailAndShipment(Long id) {
            Order order = query(id);

            LambdaQueryWrapper<OrderDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.eq(OrderDetail::getOrderId, id).orderByAsc(OrderDetail::getId);
            List<OrderDetail> orderDetails = orderDetailMapper.selectList(detailWrapper);

            LambdaQueryWrapper<Shipment> shipmentWrapper = new LambdaQueryWrapper<>();
            shipmentWrapper.eq(Shipment::getOrderId, id).last("LIMIT 1");
            Shipment shipment = shipmentMapper.selectOne(shipmentWrapper);

            List<OrderWithDetailAndShipmentVO.OrderItemDetailVO> itemVOList = orderDetails == null
                ? Collections.emptyList()
                : orderDetails.stream().map(detail -> {
                    Map<String, Object> book = fetchBookInfo(detail.getBookId());
                    long subtotal = (detail.getUnitPrice() == null ? 0L : detail.getUnitPrice())
                        * (detail.getQuantity() == null ? 0 : detail.getQuantity());
                    return OrderWithDetailAndShipmentVO.OrderItemDetailVO.builder()
                        .id(detail.getId())
                        .bookId(detail.getBookId())
                        .bookTitle(extractString(book, "title", "商品信息未知"))
                        .imageUrl(extractString(book, "imageUrl", null))
                        .unitPrice(detail.getUnitPrice())
                        .quantity(detail.getQuantity())
                        .subtotal(subtotal)
                        .build();
                }).toList();

            long itemTotalAmount = itemVOList.stream()
                .map(OrderWithDetailAndShipmentVO.OrderItemDetailVO::getSubtotal)
                .filter(java.util.Objects::nonNull)
                .reduce(0L, Long::sum);

            return OrderWithDetailAndShipmentVO.builder()
                .orderId(order.getId())
                .customerId(order.getCustomerId())
                .orderStatus(order.getStatus())
                .orderStatusText(resolveOrderStatusText(order.getStatus()))
                .orderDate(order.getOrderDate())
                .totalAmount(order.getTotalAmount())
                .remarks(order.getRemarks())
                .shippingAddress(shipment == null ? null : shipment.getShippingAddress())
                .shipmentStatus(shipment == null ? null : shipment.getStatus())
                .shipmentStatusText(resolveShipmentStatusText(shipment == null ? null : shipment.getStatus()))
                .shipDate(shipment == null ? null : shipment.getShipDate())
                .estimatedDelivery(shipment == null ? null : shipment.getEstimatedDelivery())
                .actualDelivery(shipment == null ? null : shipment.getActualDelivery())
                .trackingNumber(shipment == null ? null : shipment.getTrackingNumber())
                .items(itemVOList)
                .itemTotalAmount(itemTotalAmount)
                .build();
            }

    /**
     * 创建新订单 - 使用SEATA AT模式进行分布式事务管理
     * 
     * 事务流程：
     * 1. 创建Order记录（订单表）
     * 2. 为每个OrderItem创建OrderDetail记录（订单详情表）
     * 3. 调用ProductService通过Feign更新书籍库存（产品库存表）
     * 
     * 如果任何步骤失败，SEATA会自动回滚所有操作，确保数据一致性。
     * 
     * @param orderSubmitDTO 订单提交DTO，包含客户信息、订单项目等
     * @return 包含订单ID和状态的VO
     */
    @Override
    @CacheOperation(
        type = OperationType.UPDATE,
        keyPrefix = "order:",
        useSpEl = false
    )
    @GlobalTransactional(name = "order_create_transaction", rollbackFor = Exception.class)
    @Transactional
    public OrderSubmitVO createOrder(OrderSubmitDTO orderSubmitDTO) {
        log.info("开始创建订单，账户ID：{}", orderSubmitDTO.getCustomerId());

        // 1. 验证账户是否存在
        if (orderSubmitDTO.getCustomerId() == null) {
            throw new BaseException("账户ID不能为空");
        }

        Result<?> accountResult = accountFeignClient.queryAccount(orderSubmitDTO.getCustomerId());
        if (accountResult == null || accountResult.getCode() != 1 || accountResult.getData() == null) {
            log.error("账户不存在或验证失败，账户ID：{}", orderSubmitDTO.getCustomerId());
            throw new BaseException("账户不存在");
        }

        // 2. 验证订单项目
        if (orderSubmitDTO.getItems() == null || orderSubmitDTO.getItems().isEmpty()) {
            throw new BaseException("订单项目不能为空");
        }

        // 3. 创建订单记录
        Order order = Order.builder()
                .customerId(orderSubmitDTO.getCustomerId())
                .orderDate(orderSubmitDTO.getOrderDate())
                .totalAmount(orderSubmitDTO.getTotalAmount())
                .remarks(orderSubmitDTO.getRemarks())
                .status(0) // 初始状态：待支付
                .build();

        if (orderMapper.insert(order) <= 0) {
            throw new BaseException("创建订单失败");
        }

        log.info("订单创建成功，订单ID：{}", order.getId());

        // 3.1 创建物流记录（status=0：待发货）
        Shipment shipment = Shipment.builder()
                .orderId(order.getId())
                .shippingAddress(orderSubmitDTO.getShippingAddress())
                .status(0) // 待发货
                .build();

        try {
            shipmentService.insert(shipment);
            log.info("物流记录创建成功，订单ID：{}", order.getId());
        } catch (Exception e) {
            log.error("创建物流记录失败，订单ID：{}", order.getId(), e);
            throw new BaseException("创建物流记录失败：" + e.getMessage());
        }

        // 4. 创建订单详情并更新库存
        try {
            for (OrderItemDTO itemDTO : orderSubmitDTO.getItems()) {
                // 4.1 创建订单详情
                OrderDetail orderDetail = OrderDetail.builder()
                        .orderId(order.getId())
                        .bookId(itemDTO.getBookId())
                        .quantity(itemDTO.getQuantity())
                        .unitPrice(itemDTO.getUnitPrice())
                        .build();

                if (orderDetailMapper.insert(orderDetail) <= 0) {
                    throw new BaseException("创建订单详情失败，订单ID：" + order.getId());
                }

                // 4.2 调用Product Service更新库存（分布式事务处理）
                BookStockUpdateDTO stockUpdateDTO = BookStockUpdateDTO.builder()
                        .bookId(itemDTO.getBookId())
                        .quantity(itemDTO.getQuantity())
                        .orderId(order.getId())
                        .build();

                Result<Void> stockUpdateResult = productFeignClient.updateBookStock(stockUpdateDTO);
                if (stockUpdateResult == null || stockUpdateResult.getCode() != 1) {
                    String errorMsg = stockUpdateResult != null ? stockUpdateResult.getMsg() : "库存更新失败";
                    log.error("库存更新失败，图书ID：{}，原因：{}", itemDTO.getBookId(), errorMsg);
                    throw new BaseException("库存更新失败：" + errorMsg);
                }

                log.info("库存更新成功，图书ID：{}，销售数量：{}", itemDTO.getBookId(), itemDTO.getQuantity());
            }
        } catch (Exception e) {
            log.error("订单项目处理失败，订单ID：{}", order.getId(), e);
            // SEATA会自动回滚整个事务
            throw new BaseException("订单处理失败：" + e.getMessage());
        }

        // 5. 返回订单提交成功响应
        OrderSubmitVO submitVO = OrderSubmitVO.builder()
                .orderId(order.getId())
                .status(0)
                .timestamp(System.currentTimeMillis())
                .message("订单创建成功，等待支付")
                .build();

        log.info("订单创建完成，订单ID：{}", order.getId());
        return submitVO;
    }

    /**
     * 侦察版创建订单。
     *
     * 用途：
     * 1. 在 Zipkin 中拆出关键业务阶段；
     * 2. 排查 account 校验、订单写入、物流写入、订单项处理、库存扣减等耗时；
     * 3. 与原版 createOrder 保持并存，调用方可临时切换。
     *
     * 使用方式：
     * - 需要排查时，在 Controller 中把 orderService.createOrder(...) 临时改成
     *   orderService.createOrderProbe(...)
     * - 排查结束后再切回 createOrder(...)
     */
    @Override
    @GlobalTransactional(name = "order_create_probe_transaction", rollbackFor = Exception.class)
    @Transactional
    public OrderSubmitVO createOrderProbe(OrderSubmitDTO orderSubmitDTO) {
        log.info("[probe] 开始创建订单，账户ID：{}", orderSubmitDTO.getCustomerId());

        traceStep("validate-account", () -> {
            if (orderSubmitDTO.getCustomerId() == null) {
                throw new BaseException("账户ID不能为空");
            }

            Result<?> accountResult = accountFeignClient.queryAccount(orderSubmitDTO.getCustomerId());
            if (accountResult == null || accountResult.getCode() != 1 || accountResult.getData() == null) {
                log.error("[probe] 账户不存在或验证失败，账户ID：{}", orderSubmitDTO.getCustomerId());
                throw new BaseException("账户不存在");
            }
        });

        traceStep("validate-items", () -> {
            if (orderSubmitDTO.getItems() == null || orderSubmitDTO.getItems().isEmpty()) {
                throw new BaseException("订单项目不能为空");
            }
        });

        Order order = traceStep("insert-order", () -> {
            Order newOrder = Order.builder()
                    .customerId(orderSubmitDTO.getCustomerId())
                    .orderDate(orderSubmitDTO.getOrderDate())
                    .totalAmount(orderSubmitDTO.getTotalAmount())
                    .remarks(orderSubmitDTO.getRemarks())
                    .status(0)
                    .build();

            if (orderMapper.insert(newOrder) <= 0) {
                throw new BaseException("创建订单失败");
            }

            log.info("[probe] 订单创建成功，订单ID：{}", newOrder.getId());
            return newOrder;
        });

        traceStep("insert-shipment", () -> {
            Shipment shipment = Shipment.builder()
                    .orderId(order.getId())
                    .shippingAddress(orderSubmitDTO.getShippingAddress())
                    .status(0)
                    .build();

            try {
                shipmentService.insert(shipment);
                log.info("[probe] 物流记录创建成功，订单ID：{}", order.getId());
            } catch (Exception e) {
                log.error("[probe] 创建物流记录失败，订单ID：{}", order.getId(), e);
                throw new BaseException("创建物流记录失败：" + e.getMessage());
            }
        });

        traceStep("process-order-items", () -> {
            try {
                for (OrderItemDTO itemDTO : orderSubmitDTO.getItems()) {
                    final Long bookId = itemDTO.getBookId();

                    traceStep("insert-order-detail-" + bookId, () -> {
                        OrderDetail orderDetail = OrderDetail.builder()
                                .orderId(order.getId())
                                .bookId(itemDTO.getBookId())
                                .quantity(itemDTO.getQuantity())
                                .unitPrice(itemDTO.getUnitPrice())
                                .build();

                        if (orderDetailMapper.insert(orderDetail) <= 0) {
                            throw new BaseException("创建订单详情失败，订单ID：" + order.getId());
                        }
                    });

                    traceStep("update-book-stock-" + bookId, () -> {
                        BookStockUpdateDTO stockUpdateDTO = BookStockUpdateDTO.builder()
                                .bookId(itemDTO.getBookId())
                                .quantity(itemDTO.getQuantity())
                                .orderId(order.getId())
                                .build();

                        Result<Void> stockUpdateResult = productFeignClient.updateBookStock(stockUpdateDTO);
                        if (stockUpdateResult == null || stockUpdateResult.getCode() != 1) {
                            String errorMsg = stockUpdateResult != null ? stockUpdateResult.getMsg() : "库存更新失败";
                            log.error("[probe] 库存更新失败，图书ID：{}，原因：{}", itemDTO.getBookId(), errorMsg);
                            throw new BaseException("库存更新失败：" + errorMsg);
                        }

                        log.info("[probe] 库存更新成功，图书ID：{}，销售数量：{}", itemDTO.getBookId(), itemDTO.getQuantity());
                    });
                }
            } catch (Exception e) {
                log.error("[probe] 订单项目处理失败，订单ID：{}", order.getId(), e);
                throw new BaseException("订单处理失败：" + e.getMessage());
            }
        });

        return traceStep("build-response", () -> {
            OrderSubmitVO submitVO = OrderSubmitVO.builder()
                    .orderId(order.getId())
                    .status(0)
                    .timestamp(System.currentTimeMillis())
                    .message("订单创建成功，等待支付")
                    .build();

            log.info("[probe] 订单创建完成，订单ID：{}", order.getId());
            return submitVO;
        });
    }

    @Override
    @GlobalTransactional(name = "seckill_order_create_transaction", rollbackFor = Exception.class)
    @Transactional
    public OrderSubmitVO createSeckillOrder(SeckillOrderSubmitDTO seckillOrderSubmitDTO) {
        if (seckillOrderSubmitDTO == null || seckillOrderSubmitDTO.getRequestId() == null
                || seckillOrderSubmitDTO.getActivityId() == null || seckillOrderSubmitDTO.getCustomerId() == null
                || seckillOrderSubmitDTO.getBookId() == null) {
            throw new BaseException("秒杀订单参数不完整");
        }

        Result<?> accountResult = accountFeignClient.queryAccount(seckillOrderSubmitDTO.getCustomerId());
        if (accountResult == null || accountResult.getCode() != 1 || accountResult.getData() == null) {
            throw new BaseException("账户不存在");
        }

        Order order = Order.builder()
                .customerId(seckillOrderSubmitDTO.getCustomerId())
                .orderDate(java.time.LocalDateTime.now())
                .totalAmount(seckillOrderSubmitDTO.getSeckillPrice())
                .remarks("秒杀订单 requestId=" + seckillOrderSubmitDTO.getRequestId() + ", activityId=" + seckillOrderSubmitDTO.getActivityId())
                .status(0)
                .build();
        if (orderMapper.insert(order) <= 0) {
            throw new BaseException("创建秒杀订单失败");
        }

        OrderDetail orderDetail = OrderDetail.builder()
                .orderId(order.getId())
                .bookId(seckillOrderSubmitDTO.getBookId())
                .quantity(1)
                .unitPrice(seckillOrderSubmitDTO.getSeckillPrice())
                .build();
        if (orderDetailMapper.insert(orderDetail) <= 0) {
            throw new BaseException("创建秒杀订单详情失败");
        }

        BookStockUpdateDTO stockUpdateDTO = BookStockUpdateDTO.builder()
                .bookId(seckillOrderSubmitDTO.getBookId())
                .quantity(1)
                .orderId(order.getId())
                .build();
        Result<Void> stockUpdateResult = productFeignClient.updateBookStock(stockUpdateDTO);
        if (stockUpdateResult == null || stockUpdateResult.getCode() != 1) {
            String errorMsg = stockUpdateResult != null ? stockUpdateResult.getMsg() : "库存更新失败";
            throw new BaseException("库存更新失败：" + errorMsg);
        }

        return OrderSubmitVO.builder()
                .orderId(order.getId())
                .status(0)
                .timestamp(System.currentTimeMillis())
                .message("秒杀订单创建成功，等待支付")
                .build();
    }

    @Override
    public void markSeckillOrderFailed(String requestId, Long activityId, Long customerId, String failReason) {
        seckillFeignClient.markFailed(requestId, activityId, customerId,
                failReason == null || failReason.isBlank() ? "秒杀订单创建失败" : failReason);
        log.warn("秒杀订单失败并归还令牌，requestId={}，activityId={}，customerId={}，reason={}", requestId, activityId, customerId, failReason);
    }

    private Map<String, Object> fetchBookInfo(Long bookId) {
        if (bookId == null) {
            return null;
        }
        Result<?> result = productFeignClient.queryBook(bookId);
        if (result == null || result.getCode() != 1 || result.getData() == null) {
            return null;
        }
        Object data = result.getData();
        if (data instanceof Map<?, ?> rawMap) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) rawMap;
            return map;
        }
        try {
            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return objectMapper.convertValue(data, new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {
            });
        } catch (IllegalArgumentException e) {
            log.warn("转换图书信息失败，bookId={}", bookId, e);
            return null;
        }
    }

    private void traceStep(String spanName, Runnable action) {
        Span span = tracer.nextSpan().name(spanName).start();
        try (Tracer.SpanInScope scope = tracer.withSpan(span)) {
            action.run();
        } catch (RuntimeException e) {
            span.error(e);
            throw e;
        } catch (Exception e) {
            span.error(e);
            throw new RuntimeException(e);
        } finally {
            span.end();
        }
    }

    private <T> T traceStep(String spanName, TraceSupplier<T> action) {
        Span span = tracer.nextSpan().name(spanName).start();
        try (Tracer.SpanInScope scope = tracer.withSpan(span)) {
            return action.get();
        } catch (RuntimeException e) {
            span.error(e);
            throw e;
        } catch (Exception e) {
            span.error(e);
            throw new RuntimeException(e);
        } finally {
            span.end();
        }
    }

    @FunctionalInterface
    private interface TraceSupplier<T> {
        T get() throws Exception;
    }

    private String extractString(Map<String, Object> map, String key, String defaultValue) {
        if (map == null) {
            return defaultValue;
        }
        Object value = map.get(key);
        return value == null ? defaultValue : String.valueOf(value);
    }

    private String resolveOrderStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "待支付";
            case 1 -> "已支付";
            case 2 -> "已发货";
            case 3 -> "已收货";
            default -> "未知";
        };
    }

    private String resolveShipmentStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "待发货";
            case 1 -> "运输中";
            case 2 -> "已送达";
            default -> "未知";
        };
    }
}
