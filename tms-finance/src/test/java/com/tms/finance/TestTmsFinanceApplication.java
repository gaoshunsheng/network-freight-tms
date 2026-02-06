package com.tms.finance;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.tms.finance.mapper")
public class TestTmsFinanceApplication {
    public static void main(String[] args) {
        SpringApplication.run(TestTmsFinanceApplication.class, args);
    }
}
