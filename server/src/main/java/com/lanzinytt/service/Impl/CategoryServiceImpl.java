package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lanzinytt.entity.Category;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.CategoryMapper;
import com.lanzinytt.service.CategoryService;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public void insert(Category category) {
        if (categoryMapper.insert(category) <= 0) {
            throw new BaseException("插入分类失败");
        }
    }
}
