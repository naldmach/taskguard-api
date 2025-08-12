package com.taskguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class TaskGuardApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskGuardApplication.class, args);
    }
}
