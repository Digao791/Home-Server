package com.project.home_system.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Component 
@Data 
@ConfigurationProperties (prefix = "app.photos")
public class PhotoProperties {
    
    private String directory = "Photos";
    private String thumbnailDirectory = "./cache/thumbnails";
    private int thumbnailSize = 400;
}
