package com.lanzinytt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.lanzinytt.annotation.AdminOnly;
import com.lanzinytt.constant.RoleConstant;
import com.lanzinytt.dto.BookDTO;
import com.lanzinytt.dto.BookQueryDTO;
import com.lanzinytt.dto.BookStockUpdateDTO;
import com.lanzinytt.entity.Book;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.BookService;
import com.lanzinytt.service.R2UploadService;
import com.lanzinytt.vo.BookItemVO;
import com.lanzinytt.vo.PageVO;
import com.lanzinytt.vo.PresignedUrlVO;
import com.lanzinytt.dto.BookCoverUploadRequestDTO;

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
    
    @Autowired(required = false)
    private R2UploadService r2UploadService;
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
                .description(book.getDescription())
                .imageUrl(book.getImageUrl())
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

    /**
     * 生成图书封面上传的预签名URL
     * 前端使用返回的uploadUrl进行PUT请求上传文件
     */
    @AdminOnly(RoleConstant.ADMIN)
    @PostMapping("/cover/upload-url")
    @Operation(summary = "生成图书封面上传URL",description = "生成预签名URL用于前端直接上传到R2")
    public Result<PresignedUrlVO> generateCoverUploadUrl(
            @RequestBody BookCoverUploadRequestDTO uploadRequest) {
        
        if (r2UploadService == null) {
            log.warn("R2UploadService未配置，请检查R2配置");
            return Result.error("文件上传服务未启用");
        }
        
        log.info("生成图书封面上传URL，文件名: {}, 类型: {}", uploadRequest.getFilename(), uploadRequest.getContentType());
        PresignedUrlVO presignedUrl = r2UploadService.generateBookCoverUploadUrl(uploadRequest.getFilename(), uploadRequest.getContentType());
        return Result.success(presignedUrl);
    }

    /**
     * 更新图书库存（供订单服务调用）
     * @param bookStockUpdateDTO 库存更新信息
     * @return 更新结果
     */
    @PutMapping("/stock")
    @Operation(summary = "更新图书库存",description = "减少图书库存（用于订单提交时调用）")
    public Result<Void> updateBookStock(@RequestBody BookStockUpdateDTO bookStockUpdateDTO) {
        log.info("更新图书库存：{}", bookStockUpdateDTO);
        bookService.updateStock(bookStockUpdateDTO);
        return Result.success();
    }

}
