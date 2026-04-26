package com.lanzinytt.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.lanzinytt.dto.BookStockUpdateDTO;
import com.lanzinytt.result.Result;

/**
 * Feign客户端 - 调用Product Service
 */
@FeignClient(name = "bookstore-product-service", contextId = "productFeign")
public interface ProductFeignClient {

    /**
     * 根据图书ID查询图书信息
     * @param bookId 图书ID
     * @return 图书信息
     */
    @GetMapping("/book/query/{id}")
    Result<?> queryBook(@PathVariable("id") Long bookId);

    /**
     * 更新图书库存（用于订单提交时减少库存）
     * @param bookStockUpdateDTO 库存更新DTO
     * @return 更新结果
     */
    @PutMapping("/book/stock")
    Result<Void> updateBookStock(@RequestBody BookStockUpdateDTO bookStockUpdateDTO);
}
