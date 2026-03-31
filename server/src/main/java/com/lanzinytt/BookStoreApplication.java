package com.lanzinytt;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import lombok.extern.slf4j.Slf4j;

@SpringBootApplication
@MapperScan("com.lanzinytt.mapper")
@Slf4j
public class BookStoreApplication {
    public static void main(String[] args) {
        // TODO 增加注释
        SpringApplication.run(BookStoreApplication.class, args);
    }
}