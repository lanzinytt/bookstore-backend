package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanzinytt.dto.PublisherQueryDTO;
import com.lanzinytt.entity.Publisher;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.BookMapper;
import com.lanzinytt.mapper.PublisherMapper;
import com.lanzinytt.service.PublisherService;
import com.lanzinytt.vo.PageVO;

import com.lanzinytt.annotation.CacheOperation;
import com.lanzinytt.annotation.CacheOperation.OperationType;

@Service
public class PublisherServiceImpl implements PublisherService {

    @Autowired
    private PublisherMapper publisherMapper;

    @Autowired
    private BookMapper bookMapper;

    @Override
    @CacheOperation(
        type = OperationType.INSERT,
        keyPrefix = "publisher:",
        useSpEl = false,
        expire = 1800
    )
    public void insert(Publisher publisher) {
        if (publisherMapper.insert(publisher) <= 0) {
            throw new BaseException("插入出版商失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "publisher:",
        keySpEl = "#id",
        useSpEl = true,
        expire = 1800
    )
    public Publisher query(Long id) {
        Publisher publisher = publisherMapper.selectById(id);
        if (publisher == null) {
            throw new BaseException("出版商不存在");
        }
        return publisher;
    }

    @Override
    @CacheOperation(
        type = OperationType.UPDATE,
        keyPrefix = "publisher:",
        useSpEl = false
    )
    public void update(Publisher publisher) {
        if (publisher.getId() == null) {
            throw new BaseException("出版商ID不能为空");
        }
        if (publisherMapper.updateById(publisher) <= 0) {
            throw new BaseException("更新出版商失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.DELETE,
        keyPrefix = "publisher:",
        useSpEl = false
    )
    public void delete(Long id) {
        query(id);
        // 删除出版商前，将关联的图书的publisherId设为NULL（外键约束）
        bookMapper.setNullPublisherIdByPublisherId(id);
        if (publisherMapper.deleteById(id) <= 0) {
            throw new BaseException("删除出版商失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "publisher:page:",
        keySpEl = "#publisherQueryDTO.toString()",
        useSpEl = true,
        expire = 120
    )
    public PageVO<Publisher> pageQuery(PublisherQueryDTO publisherQueryDTO) {
        long pageNum = publisherQueryDTO.getPage() == null || publisherQueryDTO.getPage() < 1 ? 1L : publisherQueryDTO.getPage();
        long pageSize = publisherQueryDTO.getPageSize() == null || publisherQueryDTO.getPageSize() < 1 ? 10L : publisherQueryDTO.getPageSize();

        LambdaQueryWrapper<Publisher> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Publisher::getUpdateTime);

        Page<Publisher> page = publisherMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        long total = page.getTotal();
        long totalPages = (total + pageSize - 1) / pageSize;

        return PageVO.<Publisher>builder()
                .page(pageNum)
                .pageSize(pageSize)
                .total(total)
                .totalPages(totalPages)
                .list(page.getRecords())
                .build();
    }
}
