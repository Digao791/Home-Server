package com.project.home_system.services;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.project.home_system.dto.ApplicationResponse;
import com.project.home_system.dto.ApplicationRuntimeResponse;
import com.project.home_system.dto.DockerContainerDTO;
import com.project.home_system.dto.RuntimeState;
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

        public ApplicationRuntimeResponse getRuntime(Long id) {
        ApplicationResponse application = applicationService.findById(id);
        if (!hasImage(application)) {
            return new ApplicationRuntimeResponse(id, RuntimeState.NO_IMAGE, 0, 0);
        }

        List<DockerContainerDTO> containers = containersOf(projectOf(application));
        int total = containers.size();
        int running = (int) containers.stream()
                .filter(container -> "running".equals(container.state()))
                .count();

        RuntimeState state;
        if (total == 0) {
            state = RuntimeState.NOT_CREATED;
        } else if (running == 0) {
            state = RuntimeState.STOPPED;
        } else if (running < total) {
            state = RuntimeState.PARTIAL;
        } else {
            state = RuntimeState.RUNNING;
        }

        return new ApplicationRuntimeResponse(id, state, running, total);
    }

    private List<DockerContainerDTO> findContainers(Long id) {
        ApplicationResponse application = applicationService.findById(id);
        if (!hasImage(application)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Application has no Docker image");
        }
        String project = projectOf(application);
        List<DockerContainerDTO> containers = containersOf(project);
        if (containers.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No containers created for project " + project);
        }
        return containers;
    }

    private boolean hasImage(ApplicationResponse application) {
        return application.image() != null && !application.image().isBlank();
    }

    private String projectOf(ApplicationResponse application) {
        String project = ApplicationImages.projectOf(application.image());
        if (!PROJECT_NAME.matcher(project).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid project name");
        }
        return project;
    }

    private List<DockerContainerDTO> containersOf(String project) {
        return dockerService.getContainers().stream()
                .filter(c -> c.labels() != null && project.equals(c.labels().get(COMPOSE_PROJECT_LABEL)))
                .toList();
    }

    private static boolean isWeb(DockerContainerDTO container) {
        return container.names() != null
                && container.names().stream().anyMatch(name -> name.endsWith("-web"));
    }
}