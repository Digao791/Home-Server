package com.project.home_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.project.home_system.dto.DockerContainerDTO;
import com.project.home_system.dto.DockerImageDTO;
import com.project.home_system.dto.DockerStatusDTO;
import com.project.home_system.services.DockerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/docker")
@RequiredArgsConstructor
public class DockerController {

    private final DockerService dockerService;

    @GetMapping("/status")
    public DockerStatusDTO getStatus() {

        return dockerService.getStatus();
    }

    @GetMapping("/containers")
    public List<DockerContainerDTO> getContainers() {

        return dockerService.getContainers();
    }

    @GetMapping("/images")
    public List<DockerImageDTO> getImages() {

        return dockerService.getImages();
    }

    @PostMapping("/containers/{id}/start")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void startContainer(@PathVariable String id) {

        dockerService.startContainer(id);
    }

    @PostMapping("/containers/{id}/stop")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void stopContainer(@PathVariable String id) {

        dockerService.stopContainer(id);
    }

    @PostMapping("/containers/{id}/restart")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restartContainer(@PathVariable String id) {

        dockerService.restartContainer(id);
    }
}