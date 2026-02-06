package com.tms.user.config;

import com.baidu.aip.ocr.AipOcr;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "baidu.ocr")
public class BaiduOcrConfig {
    private String appId;
    private String apiKey;
    private String secretKey;

    @Bean
    public AipOcr aipOcr() {
        return new AipOcr(appId, apiKey, secretKey);
    }
}
