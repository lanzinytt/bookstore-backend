package com.lanzinytt.service;

import com.lanzinytt.dto.UserDTO;
import com.lanzinytt.entity.User;
import com.lanzinytt.vo.PageVO;

public interface UserService {

    User login(UserDTO loginDTO);

    User register(UserDTO userDTO);

    /**
     * 插入用户
     */
    void insert(User user);

    /**
     * 根据ID查询用户
     */
    User query(Long id);

    /**
     * 更新用户
     */
    void update(User user);

    /**
     * 删除用户
     */
    void delete(Long id);

    /**
     * 分页查询用户
     */
    PageVO<User> pageQuery(Long page, Long pageSize);
}
