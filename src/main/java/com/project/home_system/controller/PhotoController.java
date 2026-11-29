package com.project.home_system.controller;

import com.project.home_system.dto.PhotoGalleryResponse;
import com.project.home_system.services.PhotoService;
import com.project.home_system.services.ThumbnailService;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/photos")
@RequiredArgsConstructor
public class PhotoController {

    private final PhotoService photoService;

    private final ThumbnailService thumbnailService;

    @GetMapping
    public PhotoGalleryResponse getPhotos(

        @RequestParam(defaultValue = "")
        String path

    ) {

        return photoService.listPhotos(path);
    }

    @GetMapping("/thumbnail")
    public ResponseEntity<Resource> getThumbnail(

        @RequestParam String path

    ) throws IOException {
        System.out.println(path);

        Path original = photoService.getPhoto(path);

        System.out.println(original);
        System.out.println(Files.exists(original));
        Path thumbnail =
            thumbnailService.getThumbnail(original);

    System.out.println("Thumbnail path: " + thumbnail);
    System.out.println("Thumbnail exists: " + Files.exists(thumbnail));
        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_JPEG)
            .contentLength(Files.size(thumbnail))
            .cacheControl(CacheControl.noStore())
            .header("X-Content-Type-Options", "nosniff")
            .body(new FileSystemResource(thumbnail));
    }

    @GetMapping("/content")
    public ResponseEntity<Resource> getPhoto(

        @RequestParam String path

    ) throws IOException {

        Path original = photoService.getPhoto(path);

        return ResponseEntity.ok()
            .contentType(
                photoService.getMediaType(
                    original.getFileName().toString()
                )
            )
            .contentLength(Files.size(original))
            .cacheControl(CacheControl.noStore())
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "inline"
            )
            .header("X-Content-Type-Options", "nosniff")
            .body(new FileSystemResource(original));
    }
}