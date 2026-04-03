package com.lanzinytt.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.constant.JwtClaimsConstant;
import com.lanzinytt.context.BaseContext;
import com.lanzinytt.dto.ShareCodeDTO;
import com.lanzinytt.dto.UserDTO;
import com.lanzinytt.entity.ShareCode;
import com.lanzinytt.entity.User;
import com.lanzinytt.properties.JwtProperties;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.ShareCodeService;
import com.lanzinytt.service.UserService;
import com.lanzinytt.util.JwtUtil;
import com.lanzinytt.vo.ShareCodeVO;
import com.lanzinytt.vo.UserVO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/user")
@Slf4j
@Tag(name="用户管理",description = "用户登录注册相关接口")
public class UserController {
    
    @Autowired
    private JwtProperties jwtProperties;
    
    @Autowired
    private UserService userService;

    @Autowired
    private ShareCodeService shareCodeService;
    /**
     * 用户登录
     * @param loginDTO
     * @return
     */
    @PostMapping("/auth")
    @Operation(summary = "用户登录", description = "根据用户名和密码登录")
    public Result<UserVO> login(@RequestBody UserDTO userDTO){
        log.info("登录:{}",userDTO);
        User user=userService.login(userDTO);
        UserVO userVO=UserVO.builder().id(user.getId()).username(user.getUsername())
                        .name(user.getName()).token(getToken(user)).build();
        return Result.success(userVO);
    }    

    /**
     * 用户获取邀请码
     */
    @PostMapping("/sharecode")
    @Operation(summary = "用户获取邀请码", description = "申请一定时限的邀请码")
    public Result<ShareCodeVO> getShareCode(@RequestBody ShareCodeDTO shareCodeDTO){
        Long Id = BaseContext.getCurrentId();
        log.info("用户{}申请邀请码",Id);
        ShareCode shareCode=shareCodeService.newShareCode(shareCodeDTO);
        ShareCodeVO shareCodeVO=new ShareCodeVO();
        BeanUtils.copyProperties(shareCode, shareCodeVO);
        return Result.success(shareCodeVO);
    }

    /**
     * 用户凭邀请注册
     */
    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody UserDTO userDTO){
        log.info("用户根据邀请码注册:{}",userDTO);
        User user=userService.register(userDTO);
        UserVO userVO=UserVO.builder().id(user.getId()).username(user.getUsername())
                .name(user.getName()).token(getToken(user)).build();
        return Result.success(userVO);
    }

    /**
     * 使用jwt签名token
     * @param user
     * @return
     */
    private String getToken(User user){
        Map<String,Object> claims=new HashMap<>();
        claims.put(JwtClaimsConstant.ID,user.getId());
        return JwtUtil.createJWT(jwtProperties.getSignSecretKey(), jwtProperties.getSignTtl(), claims);
    }
}
