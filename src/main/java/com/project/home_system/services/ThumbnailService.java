package com.project.home_system.services;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.project.home_system.config.PhotoProperties;

import net.coobird.thumbnailator.Thumbnails;

@Service 
public class ThumbnailService {
    
    private final long MAX_PIXELS = 25_000_000L;
    private final PhotoProperties photoProperties;
    private final Path thumbnailRoot;

    public ThumbnailService(PhotoProperties properties) throws IOException{
        this.photoProperties = properties;
        this.thumbnailRoot = Path.of(
            properties.getThumbnailDirectory()
        ).toAbsolutePath().normalize();
        Files.createDirectories(thumbnailRoot);
    }

    public synchronized Path getThumbnail(Path original) throws IOException{
        String key = generateCacheKey(original);
        Path thumbnail = thumbnailRoot.resolve(key + ".jpg");
        if(Files.isRegularFile(thumbnail)) return thumbnail;
        validateDimensions(original);
        Path temporary = Files.createTempFile
            (thumbnailRoot, "thumbnail-", ".jpg");
        try{
            Thumbnails.of(original.toFile())
                .size(
                    photoProperties.getThumbnailSize(), 
                    photoProperties.getThumbnailSize()
                )
                .outputFormat("jpg")
                .outputQuality(0.80)
                .toFile(temporary.toFile());

            Files.move(temporary, thumbnail, StandardCopyOption.REPLACE_EXISTING);
            return thumbnail;
        } finally{
            Files.deleteIfExists(temporary);
        }
        
    }

    private void validateDimensions(Path original) throws IOException{
        try(ImageInputStream input = 
                ImageIO.createImageInputStream(original.toFile())
        ){
            if(input == null){
                throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE
                );
            }

            Iterator<ImageReader> readers = 
                ImageIO.getImageReaders(input);

            if(!readers.hasNext()){
                throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE
                );
            }

            ImageReader reader = readers.next();

            try{
                reader.setInput(input);
                long pixels = 
                (long) reader.getWidth(0) * reader.getHeight(0);

                if(pixels > MAX_PIXELS){
                    throw new ResponseStatusException(
                        HttpStatus.CONTENT_TOO_LARGE,
                        "Image resolution exceeds thumbnail limit"
                    );
                }
            }finally{
                reader.dispose();
            }
        }
    }

    private String generateCacheKey(Path original) throws IOException{
        String value = 
                original.toAbsolutePath().normalize() + "|" +
                Files.getLastModifiedTime(original) + "|" +
                Files.size(original) + "|" +
                photoProperties.getThumbnailSize();

        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                value.getBytes(StandardCharsets.UTF_8)
            );
            return HexFormat.of().formatHex(hash);
        } catch(NoSuchAlgorithmException exception){
            throw new IllegalArgumentException(exception);
        }
    }
}
