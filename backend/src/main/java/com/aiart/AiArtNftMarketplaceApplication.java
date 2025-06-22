package com.aiart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Spring Boot application class for AI Art NFT Marketplace
 * 
 * @author AI Art NFT Marketplace
 * @version 1.0.0
 */
@SpringBootApplication
@EnableMongoAuditing
@EnableAsync
@EnableScheduling
public class AiArtNftMarketplaceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiArtNftMarketplaceApplication.class, args);
    }
} 