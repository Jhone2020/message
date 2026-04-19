package com.yang.shixione;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan(basePackages = "com.yang.shixione.mapper")
@SpringBootApplication
public class ShixioneApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShixioneApplication.class, args);
    }

}
