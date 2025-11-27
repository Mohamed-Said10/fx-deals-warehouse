package com.bloomberg.fxdeals;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for FX Deals Data Warehouse.
 * This application provides REST API endpoints for importing and managing FX deal data.
 * 
 * @author Bloomberg Data Team
 * @version 1.0.0
 */
@SpringBootApplication
public class FxDealsApplication {

    public static void main(String[] args) {
        SpringApplication.run(FxDealsApplication.class, args);
    }
}
