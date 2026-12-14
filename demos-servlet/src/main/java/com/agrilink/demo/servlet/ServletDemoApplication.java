package com.agrilink.demo.servlet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ServletDemoApplication {
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ServletDemoApplication.class);
        app.setDefaultProperties(java.util.Map.of("server.port", "8081"));
        app.run(args);
    }

    @Bean
    public ServletRegistrationBean<ProductLookupServlet> productLookupServlet() {
        return new ServletRegistrationBean<>(new ProductLookupServlet(), "/servlet/products");
    }
}
