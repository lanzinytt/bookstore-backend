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
import com.lanzinytt.dto.CustomerQueryDTO;
import com.lanzinytt.entity.Customer;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.CustomerService;
import com.lanzinytt.vo.PageVO;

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

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/insert")
    @Operation(summary = "插入客户", description = "")
    public Result<Void> insert(@RequestBody Customer customer) {
        log.info("插入客户:{}", customer);
        customerService.insert(customer);
        return Result.success();
    }

    @GetMapping("/query/{id}")
    @Operation(summary = "根据客户ID查询", description = "")
    public Result<Customer> query(@PathVariable("id") Long id) {
        log.info("查询客户:{}", id);
        return Result.success(customerService.query(id));
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/update")
    @Operation(summary = "更新客户", description = "")
    public Result<Void> update(@RequestBody Customer customer) {
        log.info("更新客户:{}", customer);
        customerService.update(customer);
        return Result.success();
    }

    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/delete/{id}")
    @Operation(summary = "删除客户", description = "")
    public Result<Void> delete(@PathVariable("id") Long id) {
        log.info("删除客户:{}", id);
        customerService.delete(id);
        return Result.success();
    }

    @PostMapping("/page")
    @Operation(summary = "客户分页查询", description = "")
    public Result<PageVO<Customer>> page(@RequestBody CustomerQueryDTO customerQueryDTO) {
        log.info("客户分页查询:{}", customerQueryDTO);
        PageVO<Customer> pageVO = customerService.pageQuery(customerQueryDTO);
        return Result.success(pageVO);
    }
}
