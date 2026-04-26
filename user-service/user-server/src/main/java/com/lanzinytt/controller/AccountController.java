package com.lanzinytt.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.annotation.AdminOnly;
import com.lanzinytt.constant.JwtClaimsConstant;
import com.lanzinytt.constant.RoleConstant;
import com.lanzinytt.context.BaseContext;
import com.lanzinytt.dto.ShareCodeDTO;
import com.lanzinytt.dto.UserDTO;
import com.lanzinytt.dto.CustomerRegisterDTO;
import com.lanzinytt.entity.Account;
import com.lanzinytt.entity.ShareCode;
import com.lanzinytt.properties.JwtProperties;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.AccountService;
import com.lanzinytt.service.ShareCodeService;
import com.lanzinytt.util.JwtUtil;
import com.lanzinytt.vo.ShareCodeVO;
import com.lanzinytt.vo.AccountVO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/account")
@Slf4j
@Tag(name="账户管理",description = "账户登录、注册、邀请码相关接口")
public class AccountController {
    
    @Autowired
    private JwtProperties jwtProperties;
    
    @Autowired
    private AccountService accountService;

    @Autowired
    private ShareCodeService shareCodeService;
    
    /**
     * 账户登录
     * @param loginDTO
     * @return
     */
    @PostMapping("/auth")
    @Operation(summary = "账户登录", description = "根据用户名和密码登录")
    public Result<AccountVO> login(@RequestBody UserDTO userDTO){
        log.info("登录:{}",userDTO);
        Account account=accountService.login(userDTO);
        AccountVO accountVO=AccountVO.builder().id(account.getId()).username(account.getUsername())
                        .role(account.getRole()).token(getToken(account)).build();
        return Result.success(accountVO);
    }    

    /**
     * 获取邀请码（仅超级管理员可用）
     */
    @AdminOnly(RoleConstant.SUPER_ADMIN)
    @PostMapping("/sharecode")
    @Operation(summary = "获取邀请码", description = "申请一定时限的邀请码（需要超级管理员权限）")
    @SuppressWarnings("null")
    public Result<ShareCodeVO> getShareCode(@RequestBody ShareCodeDTO shareCodeDTO){
        Long Id = BaseContext.getCurrentId();
        log.info("账户{}申请邀请码",Id);
        ShareCode shareCode=shareCodeService.newShareCode(shareCodeDTO);
        ShareCodeVO shareCodeVO=new ShareCodeVO();
        BeanUtils.copyProperties(shareCode, shareCodeVO);
        return Result.success(shareCodeVO);
    }

    /**
     * 管理员账户凭邀请注册
     * @param userDTO
     * @return
     */
    @PostMapping("/adminRegister")
    @Operation(summary = "账户注册", description = "根据邀请码注册新账户")
    public Result<AccountVO> amdinRegister(@RequestBody UserDTO userDTO){
        log.info("账户根据邀请码注册:{}",userDTO);
        Account account=accountService.register(userDTO);
        AccountVO accountVO=AccountVO.builder().id(account.getId()).username(account.getUsername())
                .role(account.getRole()).token(getToken(account)).build();
        return Result.success(accountVO);
    }

    /**
     * 用户凭客户信息注册
     * @param customerRegisterDTO
     * @return
     */
    @PostMapping("/userRegister")
    @Operation(summary = "用户注册", description = "用户凭客户信息注册新账户")
    @SuppressWarnings("null")
    public Result<AccountVO> userRegister(@RequestBody CustomerRegisterDTO customerRegisterDTO){
        log.info("用户注册:{}",customerRegisterDTO);
        Account account=accountService.registerCustomer(customerRegisterDTO);
        AccountVO accountVO=AccountVO.builder().id(account.getId()).username(account.getUsername())
                .role(account.getRole()).token(getToken(account)).build();
        return Result.success(accountVO);
    }

    /**
     * 根据账户ID查询账户（供Feign远程调用）
     * @param id 账户ID
     * @return 账户信息
     */
    @GetMapping("/query/{id}")
    @Operation(summary = "根据账户ID查询", description = "供订单服务Feign远程调用")
    public Result<Account> query(@PathVariable("id") Long id) {
        log.info("查询账户:{}", id);
        return Result.success(accountService.query(id));
    }

    /**
     * 使用jwt签名token
     * @param account
     * @return
     */
    private String getToken(Account account){
        Map<String,Object> claims=new HashMap<>();
        claims.put(JwtClaimsConstant.ID, account.getId());
        claims.put(JwtClaimsConstant.ROLE, account.getRole());
        return JwtUtil.createJWT(jwtProperties.getSignSecretKey(), jwtProperties.getSignTtl(), claims);
    }
}
