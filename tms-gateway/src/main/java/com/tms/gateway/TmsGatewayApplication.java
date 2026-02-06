package com.tms.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class TmsGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(TmsGatewayApplication.class, args);
    }
}
