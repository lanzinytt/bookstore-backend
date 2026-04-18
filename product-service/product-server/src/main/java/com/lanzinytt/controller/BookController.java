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
import com.lanzinytt.dto.BookDTO;
import com.lanzinytt.dto.BookQueryDTO;
import com.lanzinytt.entity.Book;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.BookService;
import com.lanzinytt.vo.BookItemVO;
import com.lanzinytt.vo.PageVO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;


@RestController
@RequestMapping("/book")
@Slf4j
@Tag(name = "图书管理")
public class BookController {
    
    @Autowired
    private BookService bookService;
    /**
     * 根据图书ID查询
     * @param Id
     * @return
     */
    @GetMapping("/query/{id}")
    @Operation(summary = "根据图书ID查询",description = "")
    public Result<BookItemVO> query(@PathVariable("id") Long Id){
        log.info("查询书籍：{}",Id);
        Book book=bookService.query(Id);
        BookItemVO bookItemVO = BookItemVO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .categoryId(book.getCategoryId())
                .publisherId(book.getPublisherId())
                .price(book.getPrice())
                .stock(book.getStock())
                .build();
        return Result.success(bookItemVO);
    }

    @PostMapping("/page")
    @Operation(summary = "图书根据条件批量查询",description = "")
    public Result<PageVO<BookItemVO>> page(@RequestBody BookQueryDTO bookQueryDTO){
        log.info("图书分页查询:{}",bookQueryDTO);
        PageVO<BookItemVO> pageVO=bookService.pageQuery(bookQueryDTO);
        return Result.success(pageVO);
    }


    /**
     * 插入图书
     * @param bookDTO
     * @return
     */
    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/insert")
    @Operation(summary = "插入图书",description = "")
    public Result<Void> insert(@RequestBody BookDTO bookDTO){
        log.info("插入图书:{}",bookDTO);
        bookService.insert(bookDTO);
        return Result.success();
    }

    /**
     * 修改图书
     */
    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/update")
    @Operation(summary = "更新图书",description = "")
    public Result<Void> update(@RequestBody BookDTO bookDTO){
        log.info("插入图书:{}",bookDTO);
        bookService.update(bookDTO);
        return Result.success();
    }

    /**
     * 删除图书
     */
    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/delete/{id}")
    @Operation(summary = "删除图书",description = "")
    public Result<Void> delete(@PathVariable("id") Long id){
        log.info("删除图书:{}",id);
        bookService.delete(id);
        return Result.success();
    }

}
