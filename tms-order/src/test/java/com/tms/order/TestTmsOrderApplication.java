package com.tms.order;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.tms.order.mapper")
public class TestTmsOrderApplication {
    public static void main(String[] args) {
        SpringApplication.run(TestTmsOrderApplication.class, args);
    }
}
