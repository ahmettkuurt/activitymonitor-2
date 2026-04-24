package com.activitymonitor.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * ActivityMonitor API - Ana Spring Boot uygulaması.
 * Spring Boot 3.3 + Java 21 Virtual Threads
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.activitymonitor")
@EntityScan(basePackages = "com.activitymonitor.adapters.persistence.entity")
@EnableJpaRepositories(basePackages = "com.activitymonitor.adapters.persistence.repository")
@EnableScheduling
public class ActivityMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ActivityMonitorApplication.class, args);
    }
}
