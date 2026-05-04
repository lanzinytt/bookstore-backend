package com.lanzinytt.service.Impl;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanzinytt.constant.ShareCodeConstant;
import com.lanzinytt.dto.ShareCodeDTO;
import com.lanzinytt.entity.ShareCode;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.ShareCodeMapper;
import com.lanzinytt.service.ShareCodeService;
import com.lanzinytt.vo.PageVO;

import lombok.extern.slf4j.Slf4j;

import com.lanzinytt.annotation.CacheOperation;
import com.lanzinytt.annotation.CacheOperation.OperationType;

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

    @Override
    @CacheOperation(
        type = OperationType.INSERT,
        keyPrefix = "sharecode:",
        useSpEl = false,
        expire = 1800
    )
    public void insert(ShareCode shareCode) {
        if (shareCode == null) {
            throw new BaseException("邀请码不能为空");
        }
        if (shareCodeMapper.insert(shareCode) <= 0) {
            throw new BaseException("插入邀请码失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "sharecode:",
        keySpEl = "#id",
        useSpEl = true,
        expire = 1800
    )
    public ShareCode query(Long id) {
        ShareCode shareCode = shareCodeMapper.selectById(id);
        if (shareCode == null) {
            throw new BaseException("邀请码不存在");
        }
        return shareCode;
    }

    @Override
    @CacheOperation(
        type = OperationType.UPDATE,
        keyPrefix = "sharecode:",
        useSpEl = false
    )
    public void update(ShareCode shareCode) {
        if (shareCode.getId() == null) {
            throw new BaseException("邀请码ID不能为空");
        }
        if (shareCodeMapper.updateById(shareCode) <= 0) {
            throw new BaseException("更新邀请码失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.DELETE,
        keyPrefix = "sharecode:",
        useSpEl = false
    )
    public void delete(Long id) {
        query(id);
        if (shareCodeMapper.deleteById(id) <= 0) {
            throw new BaseException("删除邀请码失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "sharecode:page:",
        keySpEl = "T(String).valueOf(#page) + ':' + T(String).valueOf(#pageSize)",
        useSpEl = true,
        expire = 120
    )
    public PageVO<ShareCode> pageQuery(Long page, Long pageSize) {
        long pageNum = page == null || page < 1 ? 1L : page;
        long size = pageSize == null || pageSize < 1 ? 10L : pageSize;

        Page<ShareCode> pageResult = shareCodeMapper.selectPage(new Page<>(pageNum, size), null);
        long total = pageResult.getTotal();
        long totalPages = (total + size - 1) / size;

        return PageVO.<ShareCode>builder()
                .page(pageNum)
                .pageSize(size)
                .total(total)
                .totalPages(totalPages)
                .list(pageResult.getRecords())
                .build();
    }

    //TODO 用户状态可能应该得和邀请码状态有一定绑定
}
