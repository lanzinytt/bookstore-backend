package com.lanzinytt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.lanzinytt.entity.User;

@Mapper
public interface UserMapper {

    User getByUsername(@Param("username") String username);
}
