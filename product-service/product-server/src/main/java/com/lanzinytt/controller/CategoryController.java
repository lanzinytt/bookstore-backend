package com.lanzinytt.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.annotation.AdminOnly;
import com.lanzinytt.constant.RoleConstant;
import com.lanzinytt.entity.Category;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.CategoryService;
import com.lanzinytt.vo.CategoryVO;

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

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/insert")
    @Operation(summary = "插入分类", description = "")
    public Result<Void> insert(@RequestBody Category category) {
        log.info("插入分类:{}", category);
        categoryService.insert(category);
        return Result.success();
    }

    @GetMapping("/query/{id}")
    @Operation(summary = "根据分类ID查询", description = "")
    public Result<Category> query(@PathVariable("id") Long id) {
        log.info("查询分类:{}", id);
        return Result.success(categoryService.query(id));
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/update")
    @Operation(summary = "更新分类", description = "")
    public Result<Void> update(@RequestBody Category category) {
        log.info("更新分类:{}", category);
        categoryService.update(category);
        return Result.success();
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/delete/{id}")
    @Operation(summary = "删除分类", description = "")
    public Result<Void> delete(@PathVariable("id") Long id) {
        log.info("删除分类:{}", id);
        categoryService.delete(id);
        return Result.success();
    }

    @GetMapping("/list")
    @Operation(summary = "列举分类",description = "")
    public Result<List<CategoryVO>> list(){
        log.info("列举分类");
        List<CategoryVO> categoryVOs=categoryService.list();
        return Result.success(categoryVOs);
    }

}
