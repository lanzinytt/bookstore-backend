package com.lanzinytt.service;

import com.lanzinytt.dto.CustomerQueryDTO;
import com.lanzinytt.entity.Customer;
import com.lanzinytt.vo.PageVO;

public interface CustomerService {

    void insert(Customer customer);

    Customer query(Long id);

    void update(Customer customer);

    void delete(Long id);

    PageVO<Customer> pageQuery(CustomerQueryDTO customerQueryDTO);
}
