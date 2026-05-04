package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanzinytt.dto.CustomerQueryDTO;
import com.lanzinytt.entity.Customer;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.AccountMapper;
import com.lanzinytt.mapper.CustomerMapper;
import com.lanzinytt.service.CustomerService;
import com.lanzinytt.vo.PageVO;

import com.lanzinytt.annotation.CacheOperation;
import com.lanzinytt.annotation.CacheOperation.OperationType;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private AccountMapper accountMapper;

    @Override
    @CacheOperation(
        type = OperationType.INSERT,
        keyPrefix = "customer:",
        useSpEl = false,
        expire = 1800
    )
    public void insert(Customer customer) {
        if (customer.getAccountId() == null) {
            throw new BaseException("账户ID不能为空");
        }
        if (accountMapper.selectById(customer.getAccountId()) == null) {
            throw new BaseException("账户不存在");
        }
        if (customerMapper.insert(customer) <= 0) {
            throw new BaseException("插入客户失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "customer:",
        keySpEl = "#id",
        useSpEl = true,
        expire = 1800
    )
    public Customer query(Long id) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BaseException("客户不存在");
        }
        return customer;
    }

    @Override
    @CacheOperation(
        type = OperationType.UPDATE,
        keyPrefix = "customer:",
        useSpEl = false
    )
    public void update(Customer customer) {
        if (customer.getId() == null) {
            throw new BaseException("客户ID不能为空");
        }
        if (customerMapper.updateById(customer) <= 0) {
            throw new BaseException("更新客户失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.DELETE,
        keyPrefix = "customer:",
        useSpEl = false
    )
    public void delete(Long id) {
        // 删除客户前，级联删除相关的订单
        if (customerMapper.deleteById(id) <= 0) {
            throw new BaseException("删除客户失败");
        }
    }

    @Override
    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "customer:page:",
        keySpEl = "#customerQueryDTO.toString()",
        useSpEl = true,
        expire = 120
    )
    public PageVO<Customer> pageQuery(CustomerQueryDTO customerQueryDTO) {
        long pageNum = customerQueryDTO.getPage() == null || customerQueryDTO.getPage() < 1 ? 1L : customerQueryDTO.getPage();
        long pageSize = customerQueryDTO.getPageSize() == null || customerQueryDTO.getPageSize() < 1 ? 10L : customerQueryDTO.getPageSize();

        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(customerQueryDTO.getAccountId() != null, Customer::getAccountId, customerQueryDTO.getAccountId())
                .orderByDesc(Customer::getUpdateTime);

        Page<Customer> page = customerMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        long total = page.getTotal();
        long totalPages = (total + pageSize - 1) / pageSize;

        return PageVO.<Customer>builder()
                .page(pageNum)
                .pageSize(pageSize)
                .total(total)
                .totalPages(totalPages)
                .list(page.getRecords())
                .build();
    }
}
