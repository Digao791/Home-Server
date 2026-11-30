package com.project.home_system.services;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class StorageMonitorService {

    public StorageMetrics getMetrics(Path path) throws IOException {

        FileStore fileStore = Files.getFileStore(path);

        long totalBytes = fileStore.getTotalSpace();

        long availableBytes = fileStore.getUsableSpace();

        long usedBytes = totalBytes - fileStore.getUnallocatedSpace();

        double usagePercentage = totalBytes == 0
                ? 0
                : (double) usedBytes / totalBytes * 100;

        return new StorageMetrics(
                fileStore.name(),
                fileStore.type(),
                totalBytes,
                usedBytes,
                availableBytes,
                usagePercentage
        );
    }

    public record StorageMetrics(
            String name,
            String fileSystem,
            long totalBytes,
            long usedBytes,
            long availableBytes,
            double usagePercentage
    ) {}
}