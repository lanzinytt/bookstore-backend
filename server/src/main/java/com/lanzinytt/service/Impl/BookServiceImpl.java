package com.lanzinytt.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanzinytt.dto.BookDTO;
import com.lanzinytt.dto.BookQueryDTO;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.lanzinytt.entity.Book;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.BookMapper;
import com.lanzinytt.mapper.OrderDetailMapper;
import com.lanzinytt.service.BookService;
import com.lanzinytt.vo.BookItemVO;
import com.lanzinytt.vo.PageVO;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class BookServiceImpl implements BookService{

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;
    
    /**
     * 根据ID查询图书
     */
    public Book query(Long id) {
        Book book=bookMapper.selectById(id);
        if(book==null){
            throw new BaseException("图书不存在");
        }
        return book;
    }

    /**
     * 插入图书
     */
    @Override
    public void insert(BookDTO bookDTO) {
        Book book=new Book();
        BeanUtils.copyProperties(bookDTO, book);
        if(bookMapper.insert(book) <= 0){
            throw new BaseException("插入图书失败");
        }
    }

    /**
     * 更新图书
     */
    @Override
    public void update(BookDTO bookDTO) {
        Book book=new Book();
        BeanUtils.copyProperties(bookDTO, book);
        if (book.getId() == null) {
            throw new BaseException("图书ID不能为空");
        }
        if(bookMapper.updateById(book) <= 0){
            throw new BaseException("更新图书失败");
        }
    }

    /**
     * 删除图书
     */
    @Override
    public void delete(Long id) {
        query(id);
        // 删除图书前，将关联的订单详情的bookId设为NULL（外键约束）
        orderDetailMapper.setNullBookIdByBookId(id);
        if(bookMapper.deleteById(id) <= 0){
            throw new BaseException("删除图书失败");
        }
    }

    @Override
    public PageVO<BookItemVO> pageQuery(BookQueryDTO bookQueryDTO) {
        //TODO 更改pagequery内容
        long pageNum = bookQueryDTO.getPage() == null || bookQueryDTO.getPage() < 1 ? 1L : bookQueryDTO.getPage();
        long pageSize = bookQueryDTO.getPageSize() == null || bookQueryDTO.getPageSize() < 1 ? 10L : bookQueryDTO.getPageSize();

        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        boolean hasTitleLike = StringUtils.hasText(bookQueryDTO.getTitleLike());
        boolean hasAuthorLike = StringUtils.hasText(bookQueryDTO.getAuthorLike());

        wrapper.and(hasTitleLike || hasAuthorLike, w -> w
                .like(hasTitleLike, Book::getTitle, bookQueryDTO.getTitleLike())
                .or(hasTitleLike && hasAuthorLike)
                .like(hasAuthorLike, Book::getAuthor, bookQueryDTO.getAuthorLike()));

        wrapper.in(!CollectionUtils.isEmpty(bookQueryDTO.getCategoryIdList()), Book::getCategoryId, bookQueryDTO.getCategoryIdList())
            .in(!CollectionUtils.isEmpty(bookQueryDTO.getPublisherIdList()), Book::getPublisherId, bookQueryDTO.getPublisherIdList());

        Integer sortByMethod = bookQueryDTO.getSortByMethod();
        if (sortByMethod == null) {
            wrapper.orderByDesc(Book::getUpdateTime);
        } else {
            switch (sortByMethod) {
                case 1 -> wrapper.orderByAsc(Book::getPrice);
                case 2 -> wrapper.orderByDesc(Book::getPrice);
                case 3 -> wrapper.orderByAsc(Book::getStock);
                case 4 -> wrapper.orderByDesc(Book::getStock);
                default -> wrapper.orderByDesc(Book::getUpdateTime);
            }
        }

        Page<Book> page = bookMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);

        List<BookItemVO> list = page.getRecords().stream().map(book -> BookItemVO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .categoryId(book.getCategoryId())
                .publisherId(book.getPublisherId())
                .price(book.getPrice())
                .stock(book.getStock())
                .build()).collect(Collectors.toList());

        long total = page.getTotal();
        long totalPages = pageSize == 0 ? 0 : (total + pageSize - 1) / pageSize;

        return PageVO.<BookItemVO>builder()
                .page(pageNum)
                .pageSize(pageSize)
                .total(total)
                .totalPages(totalPages)
                .list(list)
                .build();
    }
    

}
