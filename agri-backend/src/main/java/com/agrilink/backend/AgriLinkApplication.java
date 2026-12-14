package com.agrilink.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.agrilink")
@EntityScan(basePackages = "com.agrilink.persistence.entity")
@EnableJpaRepositories(basePackages = "com.agrilink.persistence.jpa")
@ConfigurationPropertiesScan
public class AgriLinkApplication {
    public static void main(String[] args) {
        SpringApplication.run(AgriLinkApplication.class, args);
    }
}
