package com.example.bookshop;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 网上书店系统启动类。
 *
 * <p>SQLite 只会创建数据库文件，不会创建其父目录，因此启动前先确保 ./data 存在。</p>
 */
@SpringBootApplication
@MapperScan("com.example.bookshop.mapper")
public class BookshopApplication {

    public static void main(String[] args) throws IOException {
        Files.createDirectories(Path.of("data"));
        SpringApplication.run(BookshopApplication.class, args);
    }
}
