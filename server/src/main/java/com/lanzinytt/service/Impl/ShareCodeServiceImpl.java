package com.lanzinytt.service.Impl;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lanzinytt.constant.ShareCodeConstant;
import com.lanzinytt.dto.ShareCodeDTO;
import com.lanzinytt.entity.ShareCode;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.ShareCodeMapper;
import com.lanzinytt.service.ShareCodeService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ShareCodeServiceImpl implements ShareCodeService{
    
    @Autowired
    private ShareCodeMapper shareCodeMapper;

    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 新建邀请码
     */
    @Override
    public ShareCode newShareCode(ShareCodeDTO shareCodeDTO) {
        String code;
        ShareCode shareCode;
        int attempts=0;
        do {
            if(attempts>ShareCodeConstant.MAX_GEN_TIMES){
                throw new BaseException("未能在有效次数内生成邀请码");
            }
            attempts++;
            code=getRandomString();
            shareCode=shareCodeMapper.selectOne(new LambdaQueryWrapper<ShareCode>()
                                                .eq(ShareCode::getCode,code).last("LIMIT 1"));
        } while (shareCode!=null); //排除可能出现的邀请码重复问题
        Duration ttl = (shareCodeDTO == null || shareCodeDTO.getTimetolive() == null)
            ? ShareCodeConstant.DEFAULT_TTL
            : shareCodeDTO.getTimetolive();
        LocalDateTime expiresAt=LocalDateTime.now().plus(ttl);
        shareCode=ShareCode.builder()
            .code(code).expiresAt(expiresAt).status(true).build();
        shareCodeMapper.insert(shareCode);
        return shareCode;
    }

    /**
     * 获取随机邀请码
     * @return
     */
    private String getRandomString(){
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<ShareCodeConstant.CODE_LENTH;i++){
            sb.append(ShareCodeConstant.CHAR_POOL.charAt(RANDOM.nextInt(ShareCodeConstant.POOL_LENTH)));
        }
        return sb.toString();
    }
    //TODO 用户状态可能应该得和邀请码状态有一定绑定
}
