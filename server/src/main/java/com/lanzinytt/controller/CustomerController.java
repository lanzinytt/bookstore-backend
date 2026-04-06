package com.lanzinytt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.entity.Customer;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.CustomerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/customer")
@Slf4j
@Tag(name = "客户管理")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/insert")
    @Operation(summary = "插入客户", description = "")
    public Result<Void> insert(@RequestBody Customer customer) {
        log.info("插入客户:{}", customer);
        customerService.insert(customer);
        return Result.success();
    }
}
