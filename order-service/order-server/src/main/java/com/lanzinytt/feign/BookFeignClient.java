package com.lanzinytt.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.lanzinytt.result.Result;

/**
 * 产品服务 Feign 客户端
 * 调用 bookstore-product-service 获取图书信息
 */
@FeignClient(name = "bookstore-product-service", path = "/book")
public interface BookFeignClient {

    /**
     * 根据图书ID查询图书信息
     * @param bookId 图书ID
     * @return 图书信息
     */
    @GetMapping("/query/{id}")
    Result<?> queryBook(@PathVariable("id") Long bookId);

}
