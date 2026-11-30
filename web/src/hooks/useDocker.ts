import useSWR from "swr";

import {
    getDockerStatus,
    getDockerContainers,
    getDockerImages,
    executeDockerAction
} from "../api/docker";
import type { DockerAction } from "../types/docker";

export function useDocker() {

    const status = useSWR(
        "/api/docker/status",
        getDockerStatus,
        {
            refreshInterval: 10000
        }
    );

    const available =
        status.data?.enabled &&
        status.data?.available;

    const containers = useSWR(
        available ? "/api/docker/containers" : null,
        getDockerContainers,
        {
            refreshInterval: 5000
        }
    );

    const images = useSWR(
        available ? "/api/docker/images" : null,
        getDockerImages,
        {
            refreshInterval: 30000
        }
    );

    async function executeAction(
        id: string,
        action: DockerAction
    ): Promise<void> {

        try {

            await executeDockerAction(id, action);

        } finally {

            await containers.mutate();
        }
    }

    async function refresh() {

        const currentStatus = await status.mutate();

        if (currentStatus?.enabled && currentStatus?.available) {
            await Promise.all([
                containers.mutate(),
                images.mutate()
            ]);
        }
    }

    return {
        status: status.data,
        containers: containers.data ?? [],
        images: images.data ?? [],

        isLoading:
            status.isLoading ||
            containers.isLoading ||
            images.isLoading,

        error:
            status.error ||
            containers.error ||
            images.error,

        refresh,
        executeAction
    };
}