package com.lanzinytt.service.Impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lanzinytt.entity.Category;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.CategoryMapper;
import com.lanzinytt.service.CategoryService;
import com.lanzinytt.vo.CategoryVO;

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

    @Override
    public Category query(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BaseException("分类不存在");
        }
        return category;
    }

    @Override
    public void update(Category category) {
        if (category.getId() == null) {
            throw new BaseException("分类ID不能为空");
        }
        if (categoryMapper.updateById(category) <= 0) {
            throw new BaseException("更新分类失败");
        }
    }

    @Override
    public void delete(Long id) {
        query(id);
        if (categoryMapper.deleteById(id) <= 0) {
            throw new BaseException("删除分类失败");
        }
    }

    @Override
    public List<CategoryVO> list() {
        List<CategoryVO> categoryVOs=categoryMapper.selectList(null).stream().map(category -> CategoryVO.builder()
                .description(category.getDescription()).id(category.getId()).name(category.getName())
        .build()).collect(Collectors.toList());    
        return categoryVOs;
    }
}
