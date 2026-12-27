package com.galippala.documentmanagement.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starts the HTTP server. The commands are sent to {@code POST /command} as JSON Lines; the wiring of the modules is in
 * {@link ApplicationConfiguration}.
 */
@SpringBootApplication
public class DocumentManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(DocumentManagementApplication.class, args);
    }
}
