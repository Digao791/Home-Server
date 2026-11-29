package com.project.home_system.services;

import com.project.home_system.config.VideoProperties;
import com.project.home_system.util.MediaCacheKey;
import com.project.home_system.util.ProcessExecutor;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
public class VideoThumbnailService {

    private final VideoProperties properties;

    private final ProcessExecutor processExecutor;

    private final Path thumbnailRoot;

    public VideoThumbnailService(
        VideoProperties properties,
        ProcessExecutor processExecutor
    ) throws IOException {

        this.properties = properties;

        this.processExecutor = processExecutor;

        this.thumbnailRoot = Path.of(
            properties.getThumbnailDirectory()
        ).toAbsolutePath().normalize();

        Files.createDirectories(thumbnailRoot);
    }

    public synchronized Path getThumbnail(
        Path video
    ) throws IOException, InterruptedException {

        String key = MediaCacheKey.generate(
            video,
            "video-thumbnail-v1:"
                + properties.getThumbnailSize()
        );

        Path thumbnail =
            thumbnailRoot.resolve(key + ".jpg");

        if (Files.isRegularFile(thumbnail)) {

            return thumbnail;
        }

        Path temporary = Files.createTempFile(
            thumbnailRoot,
            "video-",
            ".jpg"
        );

        try {

            List<String> command = List.of(

                properties.getFfmpegPath(),

                "-hide_banner",

                "-loglevel", "error",

                "-nostdin",

                "-y",

                "-ss", "1",

                "-threads", "1",

                "-i", video.toString(),

                "-map", "0:V:0",

                "-frames:v", "1",

                "-vf",
                "scale="
                    + properties.getThumbnailSize()
                    + ":-2",

                "-q:v", "3",

                temporary.toString()
            );

            processExecutor.execute(
                command,
                properties.getProcessTimeoutSeconds()
            );

            if (Files.size(temporary) == 0) {

                throw new IOException(
                    "Thumbnail was not generated"
                );
            }

            Files.move(
                temporary,
                thumbnail,
                StandardCopyOption.REPLACE_EXISTING
            );

            return thumbnail;

        } finally {

            Files.deleteIfExists(temporary);
        }
    }
}