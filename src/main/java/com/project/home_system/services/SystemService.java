package com.project.home_system.services;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;

import com.project.home_system.config.StorageProperties;
import com.project.home_system.dto.Cpu;
import com.project.home_system.dto.Memory;
import com.project.home_system.dto.StorageDTO;
import com.project.home_system.dto.SystemInfoDTO;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

@Service 
public class SystemService {
    
    // Spring returns the Bean created during Configuration Service
    @SuppressWarnings("Bean created in Configuration Service") 
    private final SystemInfo systemInfo;
    private final HardwareAbstractionLayer hardware;
    private final OperatingSystem  operatingSystem;
    private final HostInfoService hostInfoService;
    private final StorageMonitorService storageMonitorService;
    private final StorageProperties storageProperties;

    public SystemService(
        SystemInfo systemInfo,
        HostInfoService hostInfoService,
        StorageMonitorService storageMonitorService,
        StorageProperties storageProperties
    ) {
        this.systemInfo = systemInfo;
        this.hardware = systemInfo.getHardware();
        this.operatingSystem = systemInfo.getOperatingSystem();
        this.hostInfoService = hostInfoService;
        this.storageMonitorService = storageMonitorService;
        this.storageProperties = storageProperties;
    }

    public SystemInfoDTO getSystemInfo(){

        String hostName = hostInfoService.getHostname(
        operatingSystem.getNetworkParams().getHostName()
        );

        String osName = hostInfoService.getOperatingSystem(
                operatingSystem.toString()
        );

        return new SystemInfoDTO(
            hostName,
            osName,
            System.getProperty("os.arch"),
            operatingSystem.getSystemUptime(),
            getCpuInfo(),
            getMemoryInfo(),
            getStorageInfo(),
            Instant.now().truncatedTo(ChronoUnit.MILLIS)
        );
    }

    public Cpu getCpuInfo(){

        CentralProcessor processor = hardware.getProcessor();
        double usage = processor.getSystemCpuLoad(500) * 100;
        double temperature = hardware.getSensors().getCpuTemperature();

        return new Cpu(
            processor.getProcessorIdentifier().getName(),
            processor.getPhysicalProcessorCount(),
            processor.getLogicalProcessorCount(),
            usage,
            temperature > 0 ? temperature : null
        );
    }

    private List<StorageDTO> getStorageInfo() {

        try {

            Path storagePath = Path.of(
                    storageProperties.getRoot()
            );

            var metrics = storageMonitorService.getMetrics(storagePath);

            return List.of(
                    new StorageDTO(
                            "Internal Storage",
                            storagePath.toString(),
                            metrics.fileSystem(),
                            metrics.totalBytes(),
                            metrics.usedBytes(),
                            metrics.availableBytes(),
                            metrics.usagePercentage()
                    )
            );

        } catch (IOException e) {
            return List.of();
        }
    }

    public Memory getMemoryInfo(){

        GlobalMemory memory = hardware.getMemory();
        long total = memory.getTotal();
        long available = memory.getAvailable();
        long used = total - available;

        double usage = 
            total > 0 ? (double) used / total * 100
                      : 0;

        return new Memory(
            total,
            used,
            available,
            usage
        );
    }

    private StorageDTO mapStorage(OSFileStore store){
        long total = store.getTotalSpace();
        long free = store.getFreeSpace();
        long available = store.getUsableSpace();
        long used = total - free;

        double usage = (double) used / total * 100;

        return new StorageDTO(
            store.getName(),
            store.getMount(),
            store.getType(),
            total,
            used,
            available,
            usage
        );
    }
}
