package com.tms.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class TmsOrderApplication {
    public static void main(String[] args) {
        SpringApplication.run(TmsOrderApplication.class, args);
    }
}
