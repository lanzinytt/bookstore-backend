package com.lanzinytt.service.Impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lanzinytt.entity.Category;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.BookMapper;
import com.lanzinytt.mapper.CategoryMapper;
import com.lanzinytt.service.CategoryService;
import com.lanzinytt.vo.CategoryVO;

import com.lanzinytt.annotation.CacheOperation;
import com.lanzinytt.annotation.CacheOperation.OperationType;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private BookMapper bookMapper;

    @Override
    @CacheOperation(
        type = OperationType.INSERT,
        keyPrefix = "category:",
        useSpEl = false,
        expire = 1800
    )
    public void insert(Category category) {
        if (categoryMapper.insert(category) <= 0) {
            throw new BaseException("插入分类失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "category:",
        keySpEl = "#id",
        useSpEl = true,
        expire = 1800
    )
    public Category query(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BaseException("分类不存在");
        }
        return category;
    }

    @Override
    @CacheOperation(
        type = OperationType.UPDATE,
        keyPrefix = "category:",
        useSpEl = false
    )
    public void update(Category category) {
        if (category.getId() == null) {
            throw new BaseException("分类ID不能为空");
        }
        if (categoryMapper.updateById(category) <= 0) {
            throw new BaseException("更新分类失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.DELETE,
        keyPrefix = "category:",
        useSpEl = false
    )
    public void delete(Long id) {
        query(id);
        // 删除分类前，将关联的图书的categoryId设为NULL（外键约束）
        bookMapper.setNullCategoryIdByCategoryId(id);
        if (categoryMapper.deleteById(id) <= 0) {
            throw new BaseException("删除分类失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "category:list",
        useSpEl = false,
        expire = 300
    )
    public List<CategoryVO> list() {
        List<CategoryVO> categoryVOs=categoryMapper.selectList(null).stream().map(category -> CategoryVO.builder()
                .description(category.getDescription()).id(category.getId()).name(category.getName())
        .build()).collect(Collectors.toList());    
        return categoryVOs;
    }
}
