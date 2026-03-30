package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import com.lanzinytt.dto.UserDTO;
import com.lanzinytt.entity.User;
import com.lanzinytt.mapper.UserMapper;
import com.lanzinytt.service.UserService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserServiceImpl implements UserService{
    
    @Autowired
    UserMapper userMapper;

    @Override
    public User login(UserDTO loginDTO) {
        String username=loginDTO.getUsername();
        String password=loginDTO.getPassword();
        
        User user=userMapper.getByUsername(username);
        if(user==null){
            //TODO 异常定义
            // throw new Exception("用户不存在");
        }
        password=DigestUtils.md5DigestAsHex(password.getBytes());
        if(!password.equals(user.getPassword())){
            //TODO 异常定义
            // throw new Exception("密码错误");
        }
        // TODO if(user.getStatus()== "DISABLE"){
        //     throw new Exception("账号被锁定");
        // }
        return user;

    }

}
