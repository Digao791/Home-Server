package com.project.home_system.services;

import com.project.home_system.config.VideoProperties;
import com.project.home_system.dto.FileResponse;
import com.project.home_system.dto.VideoGalleryResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final StorageService storageService;

    private final VideoProperties properties;

    public VideoGalleryResponse listVideos(String path) {

        String directory = validateVideoPath(path);

        List<FileResponse> entries =
            storageService.listFiles(directory);

        List<FileResponse> folders = entries.stream()
            .filter(entry ->
                entry.type().name().equals("DIRECTORY"))
            .toList();

        List<FileResponse> videos = entries.stream()
            .filter(entry ->
                entry.type().name().equals("FILE"))
            .filter(entry ->
                isSupportedVideo(entry.name()))
            .toList();

        return new VideoGalleryResponse(
            directory,
            folders,
            videos
        );
    }

    public Path getVideo(String path) {

        String validatedPath = validateVideoPath(path);

        Path file =
            storageService.getReadableFile(validatedPath);

        if (!isSupportedVideo(
                file.getFileName().toString())) {

            throw new ResponseStatusException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Unsupported video format"
            );
        }

        return file;
    }

    public MediaType getMediaType(String name) {

        return switch (getExtension(name)) {

            case "mp4", "m4v" ->
                MediaType.parseMediaType("video/mp4");

            case "webm" ->
                MediaType.parseMediaType("video/webm");

            case "ogv" ->
                MediaType.parseMediaType("video/ogg");

            default ->
                throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE
                );
        };
    }

    private boolean isSupportedVideo(String name) {

        return switch (getExtension(name)) {

            case "mp4", "m4v", "webm", "ogv" -> true;

            default -> false;
        };
    }

    private String getExtension(String name) {

        int index = name.lastIndexOf('.');

        return index < 0
            ? ""
            : name.substring(index + 1)
                .toLowerCase(Locale.ROOT);
    }

    private String validateVideoPath(String path) {

        String root = properties.getDirectory();

        if (path == null || path.isBlank()) {

            return root;
        }

        try {

            if (path.contains("\\")) {

                throw new IllegalArgumentException();
            }

            Path rootPath = Path.of(root).normalize();

            Path requestedPath =
                Path.of(path).normalize();

            if (
                requestedPath.isAbsolute() ||
                !requestedPath.startsWith(rootPath)
            ) {

                throw new IllegalArgumentException();
            }

            return requestedPath.toString()
                .replace('\\', '/');

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid video path"
            );
        }
    }
}