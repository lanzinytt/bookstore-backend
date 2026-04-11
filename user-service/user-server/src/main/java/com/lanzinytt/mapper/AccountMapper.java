package com.lanzinytt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanzinytt.entity.Account;

@Mapper
public interface AccountMapper extends BaseMapper<Account> {
    /**
     * 根据用户名返回账户实体
     * @param username
     * @return
     */
    Account getByUsername(@Param("username") String username);
}
