package com.project.home_system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data 
@Component
@ConfigurationProperties(prefix = "app.host")
public class HostProperties {

    private boolean enabled = false;

    private String hostnamePath = "/host/etc/hostname";

    private String osReleasePath = "/host/etc/os-release";
}