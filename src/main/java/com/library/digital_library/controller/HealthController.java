package com.library.digital_library.controller;

import java.sql.SQLException;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    private static final Logger logger = LoggerFactory.getLogger(HealthController.class);

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        try (var connection = dataSource.getConnection()) {
            if (connection.isValid(2)) {
                return ResponseEntity.ok("OK");
            }
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Database unavailable");
        } catch (SQLException exception) {
            logger.warn("Health check failed because the database is unavailable.", exception);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Database unavailable");
        }
    }
}
