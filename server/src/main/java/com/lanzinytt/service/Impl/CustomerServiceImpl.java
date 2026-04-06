package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lanzinytt.entity.Customer;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.CustomerMapper;
import com.lanzinytt.service.CustomerService;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Override
    public void insert(Customer customer) {
        if (customerMapper.insert(customer) <= 0) {
            throw new BaseException("插入客户失败");
        }
    }
}
