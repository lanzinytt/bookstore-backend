package com.lanzinytt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanzinytt.entity.Customer;

public interface CustomerMapper extends BaseMapper<Customer> {
    /**
     * 删除指定账户ID的所有客户
     * @param accountId 账户ID
     * @return 删除行数
     */
    int deleteByAccountId(Long accountId);
}
