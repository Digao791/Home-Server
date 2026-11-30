export interface DockerStatus {
    enabled: boolean;
    available: boolean;
    message: string;
}

export interface DockerContainer {
    Id: string;
    Names: string[];
    Image: string;
    State: string;
    Status: string;
    Created: number;
}

export interface DockerImage {
    Id: string;
    RepoTags: string[] | null;
    Size: number;
    Created: number;
}

export interface DockerContainer {
    Id: string;
    Names: string[];
    Image: string;
    State: string;
    Status: string;
    Created: number;

    managed: boolean;
    protectedContainer: boolean;
    manageable: boolean;
}

export type DockerAction =
    | "start"
    | "stop"
    | "restart";