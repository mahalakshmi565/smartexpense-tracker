package com.smartexpense.tracker.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Web MVC configuration.
 * Serves uploaded profile pictures at /uploads/** from the local uploads/ directory.
 * Directories are created eagerly at startup via @PostConstruct so the first
 * upload never fails with a "parent directory does not exist" error.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** Relative to the JVM working directory (project root when running in STS). */
    public static final String UPLOAD_BASE_DIR        = "uploads";
    public static final String UPLOAD_PROFILES_DIR    = "uploads/profile-pictures";

    /**
     * Create upload directories at startup.
     * Runs after Spring context is ready but before any request is served.
     */
    @PostConstruct
    public void createUploadDirectories() {
        try {
            Path base     = Paths.get(UPLOAD_BASE_DIR).toAbsolutePath().normalize();
            Path profiles = Paths.get(UPLOAD_PROFILES_DIR).toAbsolutePath().normalize();
            Files.createDirectories(base);
            Files.createDirectories(profiles);
        } catch (Exception e) {
            // Log but don't crash startup if directory creation fails
            System.err.println("[WebConfig] WARNING: Could not create upload directories: " + e.getMessage());
        }
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Resolve to absolute path so that /uploads/** always maps correctly
        // regardless of where STS launches the JVM from.
        String absoluteUploadPath = Paths.get(UPLOAD_BASE_DIR)
                .toAbsolutePath().normalize().toUri().toString() + "/";

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(absoluteUploadPath)
                .setCachePeriod(3600);  // cache 1 hour for browser performance
    }
}
