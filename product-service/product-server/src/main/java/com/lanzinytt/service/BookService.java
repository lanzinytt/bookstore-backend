package com.lanzinytt.service;

import com.lanzinytt.dto.BookDTO;
import com.lanzinytt.dto.BookQueryDTO;
import com.lanzinytt.dto.BookStockUpdateDTO;
import com.lanzinytt.entity.Book;
import com.lanzinytt.vo.BookItemVO;
import com.lanzinytt.vo.PageVO;

public interface BookService {

    Book query(Long id);

    void insert(BookDTO bookDTO);

    void update(BookDTO bookDTO);

    void delete(Long id);

    PageVO<BookItemVO> pageQuery(BookQueryDTO bookQueryDTO);

    /**
     * 更新图书库存
     * @param bookStockUpdateDTO 库存更新信息
     */
    void updateStock(BookStockUpdateDTO bookStockUpdateDTO);
}
