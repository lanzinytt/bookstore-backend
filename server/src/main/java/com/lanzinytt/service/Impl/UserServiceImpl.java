package com.lanzinytt.service.Impl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanzinytt.constant.MessageConstant;
import com.lanzinytt.constant.StatusConstant;
import com.lanzinytt.dto.UserDTO;
import com.lanzinytt.entity.ShareCode;
import com.lanzinytt.entity.User;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.CustomerMapper;
import com.lanzinytt.mapper.ShareCodeMapper;
import com.lanzinytt.mapper.UserMapper;
import com.lanzinytt.service.UserService;
import com.lanzinytt.vo.PageVO;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserServiceImpl implements UserService{
    
    @Autowired
    UserMapper userMapper;

    @Autowired
    ShareCodeMapper shareCodeMapper;

    @Autowired
    private CustomerMapper customerMapper;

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

    @Override
    public void insert(User user) {
        if (user == null) {
            throw new BaseException("用户不能为空");
        }
        // 密码需要MD5加密
        if (user.getPassword() != null) {
            user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes()));
        }
        if (userMapper.insert(user) <= 0) {
            throw new BaseException("插入用户失败");
        }
    }

    @Override
    public User query(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BaseException("用户不存在");
        }
        return user;
    }

    @Override
    public void update(User user) {
        if (user.getId() == null) {
            throw new BaseException("用户ID不能为空");
        }
        if (userMapper.updateById(user) <= 0) {
            throw new BaseException("更新用户失败");
        }
    }

    @Override
    public void delete(Long id) {
        query(id);
        // 删除用户前，级联删除关联的客户记录
        customerMapper.deleteByAccountId(id);
        if (userMapper.deleteById(id) <= 0) {
            throw new BaseException("删除用户失败");
        }
    }

    @Override
    public PageVO<User> pageQuery(Long page, Long pageSize) {
        long pageNum = page == null || page < 1 ? 1L : page;
        long size = pageSize == null || pageSize < 1 ? 10L : pageSize;

        Page<User> pageResult = userMapper.selectPage(new Page<>(pageNum, size), null);
        long total = pageResult.getTotal();
        long totalPages = (total + size - 1) / size;

        return PageVO.<User>builder()
                .page(pageNum)
                .pageSize(size)
                .total(total)
                .totalPages(totalPages)
                .list(pageResult.getRecords())
                .build();
    }

}
