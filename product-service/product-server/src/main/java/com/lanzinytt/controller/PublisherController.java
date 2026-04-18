package com.lanzinytt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.annotation.AdminOnly;
import com.lanzinytt.constant.RoleConstant;
import com.lanzinytt.dto.PublisherQueryDTO;
import com.lanzinytt.entity.Publisher;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.PublisherService;
import com.lanzinytt.vo.PageVO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/publisher")
@Slf4j
@Tag(name = "出版商管理")
public class PublisherController {

    @Autowired
    private PublisherService publisherService;

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/insert")
    @Operation(summary = "插入出版商", description = "")
    public Result<Void> insert(@RequestBody Publisher publisher) {
        log.info("插入出版商:{}", publisher);
        publisherService.insert(publisher);
        return Result.success();
    }

    @GetMapping("/query/{id}")
    @Operation(summary = "根据出版商ID查询", description = "")
    public Result<Publisher> query(@PathVariable("id") Long id) {
        log.info("查询出版商:{}", id);
        return Result.success(publisherService.query(id));
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/update")
    @Operation(summary = "更新出版商", description = "")
    public Result<Void> update(@RequestBody Publisher publisher) {
        log.info("更新出版商:{}", publisher);
        publisherService.update(publisher);
        return Result.success();
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/delete/{id}")
    @Operation(summary = "删除出版商", description = "")
    public Result<Void> delete(@PathVariable("id") Long id) {
        log.info("删除出版商:{}", id);
        publisherService.delete(id);
        return Result.success();
    }

    @PostMapping("/page")
    @Operation(summary = "出版商分页查询", description = "")
    public Result<PageVO<Publisher>> page(@RequestBody PublisherQueryDTO publisherQueryDTO) {
        log.info("出版商分页查询:{}", publisherQueryDTO);
        PageVO<Publisher> pageVO = publisherService.pageQuery(publisherQueryDTO);
        return Result.success(pageVO);
    }
}
