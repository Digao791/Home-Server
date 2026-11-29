package com.project.home_system.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Component 
@Data 
@ConfigurationProperties (prefix = "app.videos")
public class VideoProperties {

    private String directory = "Videos";
    private String thumbnailDirectory =
        "./cache/videos/thumbnails";

    private String metadataDirectory =
        "./cache/videos/metadata";

    private int thumbnailSize = 400;

    private String ffmpegPath = "ffmpeg";

    private String ffprobePath = "ffprobe";

    private int processTimeoutSeconds = 30;
}
