package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import com.lanzinytt.constant.MessageConstant;
import com.lanzinytt.constant.StatusConstant;
import com.lanzinytt.dto.UserDTO;
import com.lanzinytt.entity.User;
import com.lanzinytt.exception.BaseException;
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
            throw new BaseException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        password=DigestUtils.md5DigestAsHex(password.getBytes());
        if(!password.equals(user.getPassword())){
            throw new BaseException(MessageConstant.PASSWORD_ERROR);
        }
        if(user.getStatus().equals(StatusConstant.DISABLE)){
            throw new BaseException(MessageConstant.ACCOUNT_LOCKED);
        }
        return user;
    }

}
