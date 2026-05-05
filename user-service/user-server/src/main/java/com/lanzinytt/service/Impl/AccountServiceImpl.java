package com.lanzinytt.service.Impl;

import java.time.LocalDateTime;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanzinytt.constant.MessageConstant;
import com.lanzinytt.constant.RoleConstant;
import com.lanzinytt.constant.StatusConstant;
import com.lanzinytt.dto.UserDTO;
import com.lanzinytt.dto.CustomerRegisterDTO;
import com.lanzinytt.entity.Account;
import com.lanzinytt.entity.Customer;
import com.lanzinytt.entity.ShareCode;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.AccountMapper;
import com.lanzinytt.mapper.CustomerMapper;
import com.lanzinytt.mapper.ShareCodeMapper;
import com.lanzinytt.service.AccountService;
import com.lanzinytt.vo.PageVO;
import com.lanzinytt.annotation.CacheOperation;
import com.lanzinytt.annotation.CacheOperation.OperationType;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AccountServiceImpl implements AccountService{
    
    @Autowired
    AccountMapper accountMapper;

    @Autowired
    ShareCodeMapper shareCodeMapper;

    @Autowired
    private CustomerMapper customerMapper;

    /**
     * 根据账密登录
     */
    @Override
    @SuppressWarnings("null")
    public Account login(UserDTO loginDTO) {
        String username=loginDTO.getUsername();
        String password=loginDTO.getPassword();
        
        Account account=accountMapper.getByUsername(username);
        if(account==null){
            throw new BaseException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        password=DigestUtils.md5DigestAsHex(password.getBytes());
        if(!password.equals(account.getPassword())){
            throw new BaseException(MessageConstant.PASSWORD_ERROR);
        }
        if(account.getStatus().equals(StatusConstant.DISABLE)){
            throw new BaseException(MessageConstant.ACCOUNT_LOCKED);
        }
        return account;
    }

    /**
     * 根据邀请码注册
     */
    @Override
    @SuppressWarnings("null")
    public Account register(UserDTO userDTO) {
        String code = userDTO.getCode();
        ShareCode shareCode = shareCodeMapper.selectOne(new LambdaQueryWrapper<ShareCode>()
                .eq(ShareCode::getCode, code)
                .last("LIMIT 1"));
        if(shareCode == null){
            throw new BaseException("邀请码不存在");
        }
        if(!shareCode.isStatus()){
            throw new BaseException("邀请码已失效");
        }
        if(shareCode.getExpiresAt() != null && shareCode.getExpiresAt().isBefore(LocalDateTime.now())){
            shareCodeMapper.update(null, new LambdaUpdateWrapper<ShareCode>()
                .set(ShareCode::isStatus, false)
                .eq(ShareCode::getCode, code));
            throw new BaseException("邀请码已失效");
        }

        Account existed = accountMapper.getByUsername(userDTO.getUsername());
        if(existed != null){
            throw new BaseException(MessageConstant.ACCOUNT_EXISTED);
        }

        Account account = Account.builder()
                .username(userDTO.getUsername())
                .password(DigestUtils.md5DigestAsHex(userDTO.getPassword().getBytes()))
                .status(StatusConstant.ENABLE)
                .role(RoleConstant.ADMIN)
                .build();
        accountMapper.insert(account);

        shareCodeMapper.update(null, new LambdaUpdateWrapper<ShareCode>()
                .set(ShareCode::isStatus, false)
                .eq(ShareCode::getCode, code));

        return account;
    }

    @Override
    @CacheOperation(
        type = OperationType.INSERT,
        keyPrefix = "account:",
        useSpEl = false,
        expire = 1800
    )
    public void insert(Account account) {
        if (account == null) {
            throw new BaseException("账户不能为空");
        }
        // 密码需要MD5加密
        if (account.getPassword() != null) {
            account.setPassword(DigestUtils.md5DigestAsHex(Objects.requireNonNull(account.getPassword()).getBytes()));
        }
        if (account.getRole() == null) {
            account.setRole(RoleConstant.USER);
        }
        if (accountMapper.insert(account) <= 0) {
            throw new BaseException("插入账户失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "account:",
        keySpEl = "#id",
        useSpEl = true,
        expire = 1800
    )
    public Account query(Long id) {
        Account account = accountMapper.selectById(id);
        if (account == null) {
            throw new BaseException("账户不存在");
        }
        return account;
    }

    @Override
    @CacheOperation(
        type = OperationType.UPDATE,
        keyPrefix = "account:",
        useSpEl = false
    )
    public void update(Account account) {
        if (account.getId() == null) {
            throw new BaseException("账户ID不能为空");
        }
        if (accountMapper.updateById(account) <= 0) {
            throw new BaseException("更新账户失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.DELETE,
        keyPrefix = "account:",
        useSpEl = false
    )
    public void delete(Long id) {
        query(id);
        // 删除账户前，级联删除关联的客户记录
        customerMapper.deleteByAccountId(id);
        if (accountMapper.deleteById(id) <= 0) {
            throw new BaseException("删除账户失败");
        }
    }

    /**
     * 用户凭客户信息注册
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("null")
    public Account registerCustomer(CustomerRegisterDTO customerRegisterDTO) {
        String username = customerRegisterDTO.getUsername();
        
        // 检查用户名是否已存在
        Account existed = accountMapper.getByUsername(username);
        if(existed != null){
            throw new BaseException("用户名已经注册");
        }

        // 创建Account对象，设置为普通用户角色
        Account account = Account.builder()
                .username(username)
                .password(DigestUtils.md5DigestAsHex(customerRegisterDTO.getPassword().getBytes()))
                .status(StatusConstant.ENABLE)
                .role(RoleConstant.USER)
                .build();
        if (accountMapper.insert(account) <= 0) {
            throw new BaseException("创建账户失败");
        }

        // 创建Customer对象，关联到新创建的Account
        Customer customer = Customer.builder()
                .accountId(account.getId())
                .name(customerRegisterDTO.getName())
                .phone(customerRegisterDTO.getPhone())
                .address(customerRegisterDTO.getAddress())
                .registerTime(LocalDateTime.now())
                .build();
        if (customerMapper.insert(customer) <= 0) {
            throw new BaseException("创建客户资料失败");
        }

        return account;
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "account:page:",
        keySpEl = "T(String).valueOf(#page) + ':' + T(String).valueOf(#pageSize)",
        useSpEl = true,
        expire = 120
    )
    public PageVO<Account> pageQuery(Long page, Long pageSize) {
        long pageNum = page == null || page < 1 ? 1L : page;
        long size = pageSize == null || pageSize < 1 ? 10L : pageSize;

        Page<Account> pageResult = accountMapper.selectPage(new Page<>(pageNum, size), null);
        long total = pageResult.getTotal();
        long totalPages = (total + size - 1) / size;

        return PageVO.<Account>builder()
                .page(pageNum)
                .pageSize(size)
                .total(total)
                .totalPages(totalPages)
                .list(pageResult.getRecords())
                .build();
    }

}
