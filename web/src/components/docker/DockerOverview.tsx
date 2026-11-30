import {
    Container,
    Activity,
    Square,
    Layers
} from "lucide-react";

import type {
    DockerContainer,
    DockerImage
} from "../../types/docker";

interface DockerOverviewProps {
    containers: DockerContainer[];
    images: DockerImage[];
}

export default function DockerOverview({
    containers,
    images
}: DockerOverviewProps) {

    const running = containers.filter(
        container => container.State === "running"
    ).length;

    const stopped = containers.filter(
        container =>
            container.State === "exited" ||
            container.State === "created" ||
            container.State === "dead"
    ).length;

    const metrics = [
        {
            label: "Containers",
            value: containers.length,
            icon: Container
        },
        {
            label: "Running",
            value: running,
            icon: Activity
        },
        {
            label: "Stopped",
            value: stopped,
            icon: Square
        },
        {
            label: "Images",
            value: images.length,
            icon: Layers
        }
    ];

    return (
        <div className="docker-overview">
            {metrics.map(metric => {

                const Icon = metric.icon;

                return (
                    <div
                        className="docker-metric-card"
                        key={metric.label}
                    >
                        <Icon size={22} />

                        <span>{metric.label}</span>

                        <strong>{metric.value}</strong>
                    </div>
                );
            })}
        </div>
    );
}