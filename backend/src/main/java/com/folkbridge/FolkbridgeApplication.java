package com.folkbridge;

import com.folkbridge.config.RecommendationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true, prePostEnabled = true)
@EnableConfigurationProperties(RecommendationProperties.class)
public class FolkbridgeApplication {

    public static void main(String[] args) {
        SpringApplication.run(FolkbridgeApplication.class, args);
    }
}
