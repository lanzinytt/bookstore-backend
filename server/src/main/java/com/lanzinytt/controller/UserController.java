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

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {
    
    @Autowired
    private JwtProperties jwtProperties;
    
    @Autowired
    private UserService loginService;

    @PostMapping("/auth")
    public Result<UserVO> login(@RequestBody UserDTO loginDTO){
        log.info("登录:{}",loginDTO);
        User loginQuest=loginService.login(loginDTO);
        Map<String,Object> claims=new HashMap<>();
        claims.put(JwtClaimsConstant.ID,loginQuest.getId());
        String token=JwtUtil.createJWT(jwtProperties.getAdminSecretKey(), jwtProperties.getAdminTtl(), claims);
        UserVO loginVO=UserVO.builder().id(loginQuest.getId()).username(loginQuest.getUsername())
                        .name(loginQuest.getName()).token(token).build();
        return Result.success(loginVO);
    }    

}
