package com.example.hotels;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Bye, world!
 *
 */
@Slf4j
@SpringBootApplication
public class App 
{
    public static void main( String[] args ) {
        SpringApplication app = new SpringApplication(App.class);
        app.setAdditionalProfiles("dev");
        app.run(args);
        log.info("Started the server. Check out the API documentation on http://localhost:8092/swagger-ui/index.html");
    }
}
