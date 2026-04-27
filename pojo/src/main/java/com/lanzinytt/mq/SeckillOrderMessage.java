package com.lanzinytt.mq;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeckillOrderMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private String requestId;
    private Long activityId;
    private Long customerId;
    private Long bookId;
    private Double seckillPrice;
    private LocalDateTime requestTime;
}