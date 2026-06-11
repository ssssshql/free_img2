package com.freeimg;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.freeimg.mapper")
@EnableAsync
public class FreeImg2Application {

    public static void main(String[] args) {
        SpringApplication.run(FreeImg2Application.class, args);
    }
}
