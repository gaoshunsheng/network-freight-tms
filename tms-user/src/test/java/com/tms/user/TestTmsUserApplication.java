package com.tms.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

/**
 * Test Application class to replace the main TmsUserApplication during slice tests (like @WebMvcTest).
 * This prevents @MapperScan and @EnableDiscoveryClient from the main class from triggering
 * unwanted auto-configuration (like MyBatis connecting to DB or Nacos registration) during Controller tests.
 * 
 * Update: For Mapper tests, we DO need DataSource and MyBatis, but we want to control it via H2.
 * However, since we excluded DataSourceAutoConfiguration here, it breaks Mapper tests if we reuse this app class.
 * We should probably have two test app classes or remove exclusion and let profile handle it.
 * But wait, for @WebMvcTest we want to exclude DB. For @SpringBootTest(Mapper) we want DB.
 * 
 * Let's remove the exclusion here and rely on profile "test" to use H2.
 * BUT, if we remove exclusion, @WebMvcTest might try to load DB if not mocked.
 * Actually, @WebMvcTest auto-configures MockMvc but doesn't start full context unless needed.
 * 
 * Better approach: Create a separate TestApplication for Mapper tests OR just use the main application but with H2 profile.
 * 
 * Let's try to make this class a "Full Context" test app for Mapper tests, so we REMOVE exclusions.
 * And for Controller tests, we can use @MockBean to mock Service, so DB is not needed even if configured.
 */
@SpringBootApplication
@MapperScan("com.tms.user.mapper")
public class TestTmsUserApplication {
    public static void main(String[] args) {
        SpringApplication.run(TestTmsUserApplication.class, args);
    }
}
