package com.ie23s.telegram.botrunner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BotRunnerApplication {
    public static void main(String[] args) {
        SpringApplication.run(BotRunnerApplication.class, args);
    }
}
