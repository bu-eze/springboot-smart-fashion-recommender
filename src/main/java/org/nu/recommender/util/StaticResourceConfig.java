package org.nu.recommender.util;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.TimeUnit;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry
                .addResourceHandler("/images/full/**")
                .addResourceLocations("file:images/", "file:C:/product-images/full/");

        registry
                .addResourceHandler("/images/thumbs/**")
                .addResourceLocations("file:images/", "file:C:/product-images/thumbs/");

//                .setCacheControl(CacheControl.maxAge(10, TimeUnit.MINUTES).cachePublic());
    }
}

