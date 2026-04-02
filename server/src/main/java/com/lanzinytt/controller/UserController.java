package com.lanzinytt.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.constant.JwtClaimsConstant;
import com.lanzinytt.dto.UserDTO;
import com.lanzinytt.entity.User;
import com.lanzinytt.properties.JwtProperties;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.UserService;
import com.lanzinytt.util.JwtUtil;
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
    private UserService loginService;

    /**
     * 用户登录
     * @param loginDTO
     * @return
     */
    @PostMapping("/auth")
    @Operation(summary = "用户登录", description = "根据用户名和密码登录")
    public Result<UserVO> login(@RequestBody UserDTO loginDTO){
        log.info("登录:{}",loginDTO);
        User loginQuest=loginService.login(loginDTO);
        Map<String,Object> claims=new HashMap<>();
        claims.put(JwtClaimsConstant.ID,loginQuest.getId());
        String token=JwtUtil.createJWT(jwtProperties.getSignSecretKey(), jwtProperties.getSignTtl(), claims);
        UserVO loginVO=UserVO.builder().id(loginQuest.getId()).username(loginQuest.getUsername())
                        .name(loginQuest.getName()).token(token).build();
        return Result.success(loginVO);
    }    

    /**
     * 用户获取邀请码
     */

    /**
     * 用户凭邀请注册
     */
}
