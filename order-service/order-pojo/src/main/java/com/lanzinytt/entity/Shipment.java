package com.lanzinytt.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("shipment")
@Schema(description = "物流信息")
public class Shipment {

    @Schema(description = "ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "收货地址")
    private String shippingAddress;

    @Schema(description = "发货时间")
    private LocalDateTime shipDate;

    @Schema(description = "预计送达日期")
    private LocalDate estimatedDelivery;

    @Schema(description = "实际送达日期")
    private LocalDate actualDelivery;

    @Schema(description = "物流状态")
    private Integer status;

    @Schema(description = "物流单号")
    private String trackingNumber;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
