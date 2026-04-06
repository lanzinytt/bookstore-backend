package com.lanzinytt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.entity.Category;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.CategoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/category")
@Slf4j
@Tag(name = "分类管理")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @PostMapping("/insert")
    @Operation(summary = "插入分类", description = "")
    public Result<Void> insert(@RequestBody Category category) {
        log.info("插入分类:{}", category);
        categoryService.insert(category);
        return Result.success();
    }
}
