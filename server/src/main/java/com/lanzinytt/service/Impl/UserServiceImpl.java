package com.lanzinytt.service.Impl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lanzinytt.constant.MessageConstant;
import com.lanzinytt.constant.StatusConstant;
import com.lanzinytt.dto.UserDTO;
import com.lanzinytt.entity.ShareCode;
import com.lanzinytt.entity.User;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.ShareCodeMapper;
import com.lanzinytt.mapper.UserMapper;
import com.lanzinytt.service.UserService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserServiceImpl implements UserService{
    
    @Autowired
    UserMapper userMapper;

    @Autowired
    ShareCodeMapper shareCodeMapper;

    /**
     * 根据账密登录
     */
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

    /**
     * 根据邀请码注册
     */
    @Override
    public User register(UserDTO userDTO) {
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
                .eq(ShareCode::getCode, code)); //顺手更新表中无效的内容
            throw new BaseException("邀请码已失效");
        }

        User existed = userMapper.getByUsername(userDTO.getUsername());
        if(existed != null){
            throw new BaseException(MessageConstant.ACCOUNT_EXISTED);
        }

        User user = User.builder()
                .username(userDTO.getUsername())
                .password(DigestUtils.md5DigestAsHex(userDTO.getPassword().getBytes()))
                .status(StatusConstant.ENABLE)
                .build();
        userMapper.insert(user);

        shareCodeMapper.update(null, new LambdaUpdateWrapper<ShareCode>()
                .set(ShareCode::isStatus, false)
                .eq(ShareCode::getCode, code));

        return user;
    }

}
