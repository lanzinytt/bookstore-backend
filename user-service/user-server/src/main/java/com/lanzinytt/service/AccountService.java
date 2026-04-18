package com.lanzinytt.service;

import com.lanzinytt.dto.UserDTO;
import com.lanzinytt.dto.CustomerRegisterDTO;
import com.lanzinytt.entity.Account;
import com.lanzinytt.vo.PageVO;

public interface AccountService {

    Account login(UserDTO loginDTO);

    Account register(UserDTO userDTO);

    /**
     * 用户凭客户信息注册
     */
    Account registerCustomer(CustomerRegisterDTO customerRegisterDTO);

    /**
     * 插入账户
     */
    void insert(Account account);

    /**
     * 根据ID查询账户
     */
    Account query(Long id);

    /**
     * 更新账户
     */
    void update(Account account);

    /**
     * 删除账户
     */
    void delete(Long id);

    /**
     * 分页查询账户
     */
    PageVO<Account> pageQuery(Long page, Long pageSize);
}
