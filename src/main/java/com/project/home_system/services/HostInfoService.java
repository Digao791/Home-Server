package com.project.home_system.services;

import com.project.home_system.config.HostProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Service
@RequiredArgsConstructor
public class HostInfoService {

    private final HostProperties properties;

    public String getHostname(String fallback) {

        if (!properties.isEnabled()) {
            return fallback;
        }

        try {
            String hostname = Files.readString(
                    Path.of(properties.getHostnamePath())
            ).trim();

            return hostname.isBlank() ? fallback : hostname;

        } catch (IOException e) {
            log.warn("Could not read host hostname", e);
            return fallback;
        }
    }

    public String getOperatingSystem(String fallback) {

        if (!properties.isEnabled()) {
            return fallback;
        }

        try {
            return Files.readAllLines(
                    Path.of(properties.getOsReleasePath())
            ).stream()
                    .filter(line -> line.startsWith("PRETTY_NAME="))
                    .map(line -> line.substring("PRETTY_NAME=".length()))
                    .map(this::removeQuotes)
                    .filter(name -> !name.isBlank())
                    .findFirst()
                    .orElse(fallback);

        } catch (IOException e) {
            log.warn("Could not read host operating system", e);
            return fallback;
        }
    }

    private String removeQuotes(String value) {

        if (value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }

        return value;
    }
}