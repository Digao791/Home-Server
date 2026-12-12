package com.project.home_system.services;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.project.home_system.dto.ApplicationResponse;
import com.project.home_system.dto.DockerContainerDTO;
import com.project.home_system.util.ApplicationImages;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ApplicationRuntimeService {

    private static final String COMPOSE_PROJECT_LABEL = "com.docker.compose.project";
    private static final Pattern PROJECT_NAME = Pattern.compile("[a-z0-9-]+");

    private final ApplicationService applicationService;
    private final DockerService dockerService;

    public void start(Long id) {
        findContainers(id).stream()
                .sorted(Comparator.comparing(ApplicationRuntimeService::isWeb))
                .forEach(container -> dockerService.startContainer(container.id()));
    }

    public void stop(Long id) {
        findContainers(id).stream()
                .sorted(Comparator.comparing(ApplicationRuntimeService::isWeb).reversed())
                .forEach(container -> dockerService.stopContainer(container.id()));
    }

    private List<DockerContainerDTO> findContainers(Long id) {
        ApplicationResponse application = applicationService.findById(id);
        String image = application.image();
        if (image == null || image.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Application has no Docker image");
        }
        String project = ApplicationImages.projectOf(image);
        if (!PROJECT_NAME.matcher(project).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid project name");
        }
        List<DockerContainerDTO> containers = dockerService.getContainers().stream()
                .filter(c -> c.labels() != null && project.equals(c.labels().get(COMPOSE_PROJECT_LABEL)))
                .toList();
        if (containers.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No containers created for project " + project);
        }
        return containers;
    }

    private static boolean isWeb(DockerContainerDTO container) {
        return container.names() != null
                && container.names().stream().anyMatch(name -> name.endsWith("-web"));
    }
}