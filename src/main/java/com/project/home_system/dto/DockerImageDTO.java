package com.project.home_system.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DockerImageDTO(

        @JsonProperty("Id")
        String id,

        @JsonProperty("RepoTags")
        List<String> repoTags,

        @JsonProperty("Size")
        long size,

        @JsonProperty("Created")
        long created

) {}