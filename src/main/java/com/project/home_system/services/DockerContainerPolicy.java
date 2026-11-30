package com.project.home_system.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.project.home_system.dto.DockerContainerDTO;

@Component
public class DockerContainerPolicy {

    public void validateManagement(
            DockerContainerDTO container
    ) {

        if (container.isProtectedContainer()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This container is protected"
            );
        }

        if (!container.isManaged()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This container is not managed by Home-System"
            );
        }
    }
}