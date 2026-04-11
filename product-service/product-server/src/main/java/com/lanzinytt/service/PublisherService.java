package com.lanzinytt.service;

import com.lanzinytt.dto.PublisherQueryDTO;
import com.lanzinytt.entity.Publisher;
import com.lanzinytt.vo.PageVO;

public interface PublisherService {

    void insert(Publisher publisher);

    Publisher query(Long id);

    void update(Publisher publisher);

    void delete(Long id);

    PageVO<Publisher> pageQuery(PublisherQueryDTO publisherQueryDTO);
}
