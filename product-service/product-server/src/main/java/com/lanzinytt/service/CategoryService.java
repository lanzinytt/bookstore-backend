package com.lanzinytt.service;

import java.util.List;

import com.lanzinytt.entity.Category;
import com.lanzinytt.vo.CategoryVO;

public interface CategoryService {

    void insert(Category category);

    Category query(Long id);

    void update(Category category);

    void delete(Long id);

    List<CategoryVO> list();
}
