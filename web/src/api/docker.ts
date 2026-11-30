import { apiRequest } from "./client";

import type {
    DockerStatus,
    DockerContainer,
    DockerImage,
    DockerAction
} from "../types/docker";

export function getDockerStatus(): Promise<DockerStatus> {
    return apiRequest<DockerStatus>("/api/docker/status");
}

export function getDockerContainers(): Promise<DockerContainer[]> {
    return apiRequest<DockerContainer[]>("/api/docker/containers");
}

export function getDockerImages(): Promise<DockerImage[]> {
    return apiRequest<DockerImage[]>("/api/docker/images");
}

export function executeDockerAction(
    id: string,
    action: DockerAction
): Promise<void> {

    return apiRequest<void>(
        `/api/docker/containers/${id}/${action}`,
        {
            method: "POST"
        }
    );
}