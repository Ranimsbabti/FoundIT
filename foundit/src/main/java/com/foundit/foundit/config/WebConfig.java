package com.foundit.foundit.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

// sert les photos uploadees : GET /uploads/xxx.jpg
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${foundit.upload.dir:uploads}")
    private String dossier;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String chemin = Paths.get(dossier).toAbsolutePath().normalize().toUri().toString();
        if (!chemin.endsWith("/")) {
            chemin += "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(chemin);
    }
}
