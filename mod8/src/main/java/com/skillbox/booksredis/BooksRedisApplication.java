package com.skillbox.booksredis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class BooksRedisApplication {
    public static void main(String[] args) {
        SpringApplication.run(BooksRedisApplication.class, args);
    }
}
