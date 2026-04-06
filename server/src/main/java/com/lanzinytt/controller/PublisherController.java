package com.lanzinytt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.entity.Publisher;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.PublisherService;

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

    @PostMapping("/insert")
    @Operation(summary = "插入出版商", description = "")
    public Result<Void> insert(@RequestBody Publisher publisher) {
        log.info("插入出版商:{}", publisher);
        publisherService.insert(publisher);
        return Result.success();
    }
}
