package com.project.home_system.services;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import com.project.home_system.config.DockerProperties;
import com.project.home_system.dto.DockerContainerDTO;
import com.project.home_system.dto.DockerImageDTO;
import com.project.home_system.dto.DockerStatusDTO;

import lombok.extern.slf4j.Slf4j;

import org.springframework.web.client.RestClientResponseException;

import com.project.home_system.dto.DockerAction;

@Slf4j
@Service
public class DockerService {


    private final DockerProperties properties;
    private final RestClient dockerClient;
    private final DockerContainerPolicy containerPolicy;

    public DockerService(
            DockerProperties properties,
            @Qualifier("dockerRestClient")
            RestClient dockerClient,
            DockerContainerPolicy containerPolicy
    ) {
        this.properties = properties;
        this.dockerClient = dockerClient;
        this.containerPolicy = containerPolicy;
    }

    public DockerStatusDTO getStatus() {

        if (!properties.isEnabled()) {

            return new DockerStatusDTO(
                    false,
                    false,
                    "Docker integration is disabled"
            );
        }

        try {

            String response = dockerClient.get()
                    .uri("/_ping")
                    .retrieve()
                    .body(String.class);

            boolean available = "OK".equals(response);

            return new DockerStatusDTO(
                    true,
                    available,
                    available
                            ? "Docker is available"
                            : "Unexpected Docker response"
            );

        } catch (RestClientException e) {

            return new DockerStatusDTO(
                    true,
                    false,
                    "Docker is unavailable"
            );
        }
    }

    public List<DockerContainerDTO> getContainers() {

        ensureEnabled();

        try {

            DockerContainerDTO[] containers = dockerClient.get()
                    .uri("/containers/json?all=true")
                    .retrieve()
                    .body(DockerContainerDTO[].class);

            return containers == null
                    ? List.of()
                    : Arrays.asList(containers);

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not retrieve Docker containers",
                    e
            );
        }
    }

    public List<DockerImageDTO> getImages() {

        ensureEnabled();

        try {

            DockerImageDTO[] images = dockerClient.get()
                    .uri("/images/json")
                    .retrieve()
                    .body(DockerImageDTO[].class);

            return images == null
                    ? List.of()
                    : Arrays.asList(images);

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not retrieve Docker images",
                    e
            );
        }
    }

    private void ensureEnabled() {

        if (!properties.isEnabled()) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Docker integration is disabled"
            );
        }
    }

    public DockerContainerDTO getContainerById(String id) {

        if (id == null || !id.matches("[a-f0-9]{64}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid container ID"
            );
        }

        return getContainers()
                .stream()
                .filter(container ->
                        container.id().equals(id)
                )
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Container not found"
                        )
                );
    }

    public void startContainer(String id) {

        executeAction(id, DockerAction.START);
    }

    public void stopContainer(String id) {

        executeAction(id, DockerAction.STOP);
    }

    public void restartContainer(String id) {

        executeAction(id, DockerAction.RESTART);
    }

    private void executeAction(
            String id,
            DockerAction action
    ) {

        ensureEnabled();

        DockerContainerDTO container = getContainerById(id);

        containerPolicy.validateManagement(container);

        try {

            dockerClient.post()
                    .uri(
                        "/containers/{id}/{action}",
                        container.id(),
                        action.getValue()
                    )
                    .contentLength(0)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException e) {

            int status = e.getStatusCode().value();
            log.error(
                "Docker action {} failed for container {}. HTTP {}. Response: {}",
                action,
                id,
                status,
                e.getResponseBodyAsString()
            );

            if (status == 404) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Container not found"
                );
            }

            if (status == 409) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Container operation conflict"
                );
            }

            if (status == 403) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Operation denied by Docker proxy"
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Docker rejected the operation",
                    e
            );

        } catch (RestClientException e) {


            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not confirm Docker operation",
                    e
            );
        }
    }
}