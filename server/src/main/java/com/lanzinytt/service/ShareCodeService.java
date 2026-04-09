package com.lanzinytt.service;

import com.lanzinytt.dto.ShareCodeDTO;
import com.lanzinytt.entity.ShareCode;
import com.lanzinytt.vo.PageVO;

public interface ShareCodeService{

    ShareCode newShareCode(ShareCodeDTO shareCodeDTO);

    /**
     * 插入邀请码
     */
    void insert(ShareCode shareCode);

    /**
     * 根据ID查询邀请码
     */
    ShareCode query(Long id);

    /**
     * 更新邀请码
     */
    void update(ShareCode shareCode);

    /**
     * 删除邀请码
     */
    void delete(Long id);

    /**
     * 分页查询邀请码
     */
    PageVO<ShareCode> pageQuery(Long page, Long pageSize);
}
