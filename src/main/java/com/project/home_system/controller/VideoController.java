package com.project.home_system.controller;

import com.project.home_system.dto.VideoGalleryResponse;
import com.project.home_system.dto.VideoMetadataDTO;
import com.project.home_system.services.VideoMetadataService;
import com.project.home_system.services.VideoService;
import com.project.home_system.services.VideoThumbnailService;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;


import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;
    private final VideoThumbnailService videoThumbnailService;
    private final VideoMetadataService videoMetadataService;

    @GetMapping
    public VideoGalleryResponse getVideos(

        @RequestParam(defaultValue = "")
        String path

    ) {

        return videoService.listVideos(path);
    }

    @GetMapping("/stream")
    public ResponseEntity<Resource> streamVideo(

        @RequestParam String path

    ) {

        Path video = videoService.getVideo(path);

        Resource resource =
            new FileSystemResource(video);

        return ResponseEntity.ok()
            .contentType(
                videoService.getMediaType(
                    video.getFileName().toString()
                )
            )
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "inline"
            )
            .header(
                HttpHeaders.ACCEPT_RANGES,
                "bytes"
            )
            .header(
                "X-Content-Type-Options",
                "nosniff"
            )
            .cacheControl(CacheControl.noStore())
            .body(resource);
    }

    @GetMapping("/thumbnail")
    public ResponseEntity<Resource> getThumbnail(
        @RequestParam String path
    ) {

        Path video = videoService.getVideo(path);

        try {

            Path thumbnail =
                videoThumbnailService.getThumbnail(video);

            return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .contentLength(Files.size(thumbnail))
                .cacheControl(CacheControl.noStore())
                .header(
                    "X-Content-Type-Options",
                    "nosniff"
                )
                .body(new FileSystemResource(thumbnail));

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Thumbnail generation interrupted",
                exception
            );

        } catch (IOException exception) {

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Could not generate video thumbnail",
                exception
            );
        }
    }

    @GetMapping("/metadata")
    public VideoMetadataDTO getMetadata(
        @RequestParam String path
    ) {

        Path video = videoService.getVideo(path);

        try {

            return videoMetadataService.getMetadata(video);

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Metadata extraction interrupted",
                exception
            );

        } catch (IOException exception) {

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Could not extract video metadata",
                exception
            );
        }
    }
}