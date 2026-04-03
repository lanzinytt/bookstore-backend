package com.lanzinytt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanzinytt.entity.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    /**
     * 根据用户名返回用户实体
     * @param username
     * @return
     */
    User getByUsername(@Param("username") String username);
}
