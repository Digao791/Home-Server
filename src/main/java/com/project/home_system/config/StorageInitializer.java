package com.project.home_system.config;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class StorageInitializer implements ApplicationRunner {

    private final StorageProperties storageProperties;
    private final PhotoProperties photoProperties;
    private final VideoProperties videoProperties;

    @Override
    public void run(ApplicationArguments args) throws Exception {

        Path root = Path.of(storageProperties.getRoot())
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(root);

        Files.createDirectories(
                root.resolve(photoProperties.getDirectory())
        );

        Files.createDirectories(
                root.resolve(videoProperties.getDirectory())
        );

        log.info("Storage initialized at {}", root);
    }
}