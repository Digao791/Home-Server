package com.project.home_system.dto;

public record DockerStatusDTO(

        boolean enabled,

        boolean available,

        String message

) {}