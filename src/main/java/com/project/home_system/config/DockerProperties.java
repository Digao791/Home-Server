package com.project.home_system.config;

import lombok.Getter;
import lombok.Setter;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.docker")
public class DockerProperties {

    private boolean enabled = false;

    private String hostUrl = "http://localhost:2375";
}