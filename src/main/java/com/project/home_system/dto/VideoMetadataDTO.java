package com.project.home_system.dto;

public record VideoMetadataDTO(

    Double durationSeconds,

    Integer width,

    Integer height,

    String videoCodec,

    String audioCodec,

    Long bitRate,

    Long sizeBytes

) {}