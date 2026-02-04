package com.example.memory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class EnhancedMemoryApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(EnhancedMemoryApplication.class, args);
    }
}