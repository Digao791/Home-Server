package com.project.home_system.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DockerContainerDTO(

        @JsonProperty("Id")
        String id,

        @JsonProperty("Names")
        List<String> names,

        @JsonProperty("Image")
        String image,

        @JsonProperty("State")
        String state,

        @JsonProperty("Status")
        String status,

        @JsonProperty("Created")
        long created,

        @JsonProperty(
            value = "Labels",
            access = JsonProperty.Access.WRITE_ONLY
        )
        Map<String, String> labels

) {

    @JsonProperty("managed")
    public boolean isManaged() {

        return labels != null &&
                "true".equalsIgnoreCase(
                    labels.get("homesystem.managed")
                );
    }

    @JsonProperty("protectedContainer")
    public boolean isProtectedContainer() {

        return labels != null &&
                "true".equalsIgnoreCase(
                    labels.get("homesystem.protected")
                );
    }

    @JsonProperty("manageable")
    public boolean isManageable() {

        return isManaged() && !isProtectedContainer();
    }

}