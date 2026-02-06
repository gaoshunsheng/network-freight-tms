package com.tms.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.tms.user.mapper")
public class TmsUserApplication {
    public static void main(String[] args) {
        SpringApplication.run(TmsUserApplication.class, args);
    }
}
