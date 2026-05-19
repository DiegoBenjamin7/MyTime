package com.mytime.app.config;

import com.mytime.app.service.MyTimeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seed(MyTimeService service) {
        return ignored -> service.seedData();
    }
}
