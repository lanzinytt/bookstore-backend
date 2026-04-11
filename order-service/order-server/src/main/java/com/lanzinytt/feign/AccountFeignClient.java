package com.lanzinytt.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.lanzinytt.result.Result;

/**
 * 用户服务 Feign 客户端
 * 调用 bookstore-user-service 获取用户账户信息
 */
@FeignClient(name = "bookstore-user-service", path = "/account")
public interface AccountFeignClient {

    /**
     * 根据账户ID查询账户信息
     * @param accountId 账户ID
     * @return 账户信息
     */
    @GetMapping("/query/{id}")
    Result<?> queryAccount(@PathVariable("id") Long accountId);

}
