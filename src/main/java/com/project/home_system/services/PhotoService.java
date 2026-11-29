package com.project.home_system.services;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.project.home_system.config.PhotoProperties;
import com.project.home_system.dto.FileResponse;
import com.project.home_system.dto.PhotoGalleryResponse;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor
public class PhotoService {
    
    private final StorageService storageService;
    private final PhotoProperties photoProperties;

    public PhotoGalleryResponse listPhotos(String path){
        String directory = validatePhotoPath(path);
        List<FileResponse> entries = storageService.listFiles(path);
        List<FileResponse> albuns = entries.stream()
                        .filter(entry -> entry.type().name().equals("DIRECTORY"))
                        .toList();
        List<FileResponse> photos = entries.stream()
                        .filter(entry -> entry.type().name().equals("FILE"))
                        .filter(entry -> isSupportedImage(entry.name()))
                        .toList();

        return new PhotoGalleryResponse(
            directory,
            albuns,
            photos
        );
    }

    public Path getPhoto(String path){
        String validatePath = validatePhotoPath(path);
        Path file = storageService.getReadableFile(validatePath);
        if(!isSupportedImage(file.getFileName().toString())){
            throw new ResponseStatusException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Unsupported image format"
            );
        }

        return file;
    }

    public MediaType getMediaType(String name){
        return switch(getExtension(name)){
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "gif" -> MediaType.IMAGE_GIF;
            default -> throw new ResponseStatusException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE
            );
        };
    }

    
    private String getExtension(String name){
        int index = name.lastIndexOf('.');
        return index < 0 ?
                "" : name.substring(index + 1).toLowerCase(Locale.ROOT);
    }

    private boolean isSupportedImage(String name){
        return switch(getExtension(name)){
            case "jpg", "jpeg", "png", "gif" -> true;
            default -> false;
        };
    }

    private String validatePhotoPath(String path){
        String root = photoProperties.getDirectory();
        if(path == null || path.isBlank()) return root;

        try{
            if(path.contains("\\")) throw new IllegalArgumentException();
            Path rootPath = Path.of(root).normalize();
            Path requestedPath = Path.of(path).normalize();

            if(requestedPath.isAbsolute() || !requestedPath.startsWith(rootPath))
                throw new IllegalArgumentException();

            return requestedPath.toString().replace('\\', '/');
        } catch(IllegalArgumentException exception){
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid photo path"
            );
        }
    }
}
