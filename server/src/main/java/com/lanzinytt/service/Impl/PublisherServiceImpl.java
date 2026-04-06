package com.lanzinytt.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lanzinytt.entity.Publisher;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.PublisherMapper;
import com.lanzinytt.service.PublisherService;

@Service
public class PublisherServiceImpl implements PublisherService {

    @Autowired
    private PublisherMapper publisherMapper;

    @Override
    public void insert(Publisher publisher) {
        if (publisherMapper.insert(publisher) <= 0) {
            throw new BaseException("插入出版商失败");
        }
    }
}
