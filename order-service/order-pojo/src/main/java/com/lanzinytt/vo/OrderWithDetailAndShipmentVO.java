package com.lanzinytt.vo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单聚合详情")
public class OrderWithDetailAndShipmentVO {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "订单状态")
    private Integer orderStatus;

    @Schema(description = "订单状态文案")
    private String orderStatusText;

    @Schema(description = "下单时间")
    private LocalDateTime orderDate;

    @Schema(description = "订单总额，单位分")
    private Long totalAmount;

    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "收货地址")
    private String shippingAddress;

    @Schema(description = "物流状态")
    private Integer shipmentStatus;

    @Schema(description = "物流状态文案")
    private String shipmentStatusText;

    @Schema(description = "发货时间")
    private LocalDateTime shipDate;

    @Schema(description = "预计送达日期")
    private LocalDate estimatedDelivery;

    @Schema(description = "实际送达日期")
    private LocalDate actualDelivery;

    @Schema(description = "物流单号")
    private String trackingNumber;

    @Schema(description = "订单商品")
    private List<OrderItemDetailVO> items;

    @Schema(description = "商品小计，单位分")
    private Long itemTotalAmount;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "订单商品明细")
    public static class OrderItemDetailVO {

        @Schema(description = "订单详情ID")
        private Long id;

        @Schema(description = "图书ID")
        private Long bookId;

        @Schema(description = "商品名称")
        private String bookTitle;

        @Schema(description = "商品封面")
        private String imageUrl;

        @Schema(description = "单价，单位分")
        private Long unitPrice;

        @Schema(description = "数量")
        private Integer quantity;

        @Schema(description = "小计，单位分")
        private Long subtotal;
    }
}