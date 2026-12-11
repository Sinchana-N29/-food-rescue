package com.foodrescue.javafx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.foodrescue.javafx")
@EntityScan(basePackages = "com.foodrescue.javafx.examplefeature")
@EnableJpaRepositories(basePackages = "com.foodrescue.javafx.examplefeature")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}