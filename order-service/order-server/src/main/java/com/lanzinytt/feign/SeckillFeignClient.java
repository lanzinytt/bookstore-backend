package com.lanzinytt.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.lanzinytt.result.Result;

@FeignClient(name = "bookstore-seckill-service", contextId = "seckillFeign")
public interface SeckillFeignClient {

    @PostMapping("/seckill/internal/record/{requestId}/success")
    Result<Void> markSuccess(@PathVariable("requestId") String requestId, @RequestParam("orderId") Long orderId);

    @PostMapping("/seckill/internal/record/{requestId}/failed")
    Result<Void> markFailed(@PathVariable("requestId") String requestId,
            @RequestParam("activityId") Long activityId,
            @RequestParam("customerId") Long customerId,
            @RequestParam("failReason") String failReason);
}