package com.lanzinytt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanzinytt.entity.Book;

public interface BookMapper extends BaseMapper<Book>{
    /**
     * 将指定分类ID的所有图书的categoryId设为NULL
     * @param categoryId 分类ID
     * @return 更新行数
     */
    int setNullCategoryIdByCategoryId(Long categoryId);
    
    /**
     * 将指定出版商ID的所有图书的publisherId设为NULL
     * @param publisherId 出版商ID
     * @return 更新行数
     */
    int setNullPublisherIdByPublisherId(Long publisherId);

    /**
     * 原子扣减库存：仅当库存充足时更新，避免并发超卖
     */
    int deductStock(Long bookId, Integer quantity);
}
