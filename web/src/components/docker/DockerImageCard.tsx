import { Layers } from "lucide-react";

import type { DockerImage } from "../../types/docker";

interface DockerImageCardProps {
    image: DockerImage;
}

function formatSize(bytes: number): string {

    if (bytes >= 1024 ** 3) {
        return `${(bytes / 1024 ** 3).toFixed(2)} GiB`;
    }

    return `${(bytes / 1024 ** 2).toFixed(2)} MiB`;
}

export default function DockerImageCard({
    image
}: DockerImageCardProps) {

    const tags = image.RepoTags?.length
        ? image.RepoTags
        : ["Untagged image"];

    return (
        <article className="docker-container-card">

            <div className="docker-card-header">

                <Layers size={24} />

                <div className="docker-card-title">
                    {tags.map(tag => (
                        <h3 key={tag}>{tag}</h3>
                    ))}
                </div>

                <strong>{formatSize(image.Size)}</strong>

            </div>

            <div className="docker-card-details">

                <span>
                    ID: {
                        image.Id
                            .replace(/^sha256:/, "")
                            .substring(0, 12)
                    }
                </span>

                <span>
                    Created: {
                        new Date(
                            image.Created * 1000
                        ).toLocaleString()
                    }
                </span>

            </div>

        </article>
    );
}