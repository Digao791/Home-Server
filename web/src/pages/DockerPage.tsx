import { useState } from "react";

import {
    Container,
    RefreshCw,
    Search,
    AlertCircle
} from "lucide-react";

import { useDocker } from "../hooks/useDocker";

import DockerOverview from
    "../components/docker/DockerOverview";

import DockerContainerCard from
    "../components/docker/DockerContainerCard";

import DockerImageCard from
    "../components/docker/DockerImageCard";

import "../styles/DockerPage.css";

type DockerTab = "containers" | "images";

export default function DockerPage() {

    const [activeTab, setActiveTab] =
        useState<DockerTab>("containers");

    const [search, setSearch] = useState("");

    const [refreshing, setRefreshing] = useState(false);

    const {
        status,
        containers,
        images,
        isLoading,
        error,
        refresh,
        executeAction
    } = useDocker();

    const query = search.trim().toLowerCase();

    const filteredContainers = containers.filter(container =>
        container.Names?.some(name =>
            name.toLowerCase().includes(query)
        ) ||
        container.Image.toLowerCase().includes(query) ||
        container.State.toLowerCase().includes(query)
    );

    const filteredImages = images.filter(image =>
        image.RepoTags?.some(tag =>
            tag.toLowerCase().includes(query)
        ) ||
        image.Id.toLowerCase().includes(query)
    );

    async function handleRefresh() {

        setRefreshing(true);

        try {
            await refresh();
        } finally {
            setRefreshing(false);
        }
    }

    return (
        <div className="docker-page">

            <header className="docker-page-header">

                <div>
                    <h1>
                        <Container size={28} />
                        Docker Management
                    </h1>

                    <p>Manage your local infrastructure</p>
                </div>

                <button
                    className="docker-button"
                    onClick={handleRefresh}
                    disabled={refreshing}
                >
                    <RefreshCw size={18} />
                    {refreshing ? "Refreshing..." : "Refresh"}
                </button>

            </header>

            <div className="docker-connection">

                <span className={
                    status?.available
                        ? "docker-dot connected"
                        : "docker-dot"
                } />

                {status?.message ?? "Checking Docker connection..."}

            </div>

            {error && (
                <div className="docker-error">
                    <AlertCircle size={20} />
                    Could not retrieve Docker information.
                </div>
            )}

            {isLoading && <p>Loading Docker information...</p>}

            {status?.available && (
                <>
                    <DockerOverview
                        containers={containers}
                        images={images}
                    />

                    <div className="docker-toolbar">

                        <div className="docker-tabs">

                            <button
                                className={
                                    activeTab === "containers"
                                        ? "active"
                                        : ""
                                }
                                onClick={() =>
                                    setActiveTab("containers")
                                }
                            >
                                Containers ({containers.length})
                            </button>

                            <button
                                className={
                                    activeTab === "images"
                                        ? "active"
                                        : ""
                                }
                                onClick={() =>
                                    setActiveTab("images")
                                }
                            >
                                Images ({images.length})
                            </button>

                        </div>

                        <div className="docker-search">

                            <Search size={18} />

                            <input
                                placeholder="Search..."
                                value={search}
                                onChange={event =>
                                    setSearch(event.target.value)
                                }
                            />

                        </div>

                    </div>

                    <div className="docker-list">

                        {activeTab === "containers" ? (

                            filteredContainers.length ? (

                                filteredContainers.map(container => (
                                    <DockerContainerCard
                                        key={container.Id}
                                        container={container}
                                        onAction={executeAction}
                                    />
                                ))

                            ) : (
                                <p>No containers found.</p>
                            )

                        ) : (

                            filteredImages.length ? (

                                filteredImages.map(image => (
                                    <DockerImageCard
                                        key={image.Id}
                                        image={image}
                                    />
                                ))

                            ) : (
                                <p>No images found.</p>
                            )

                        )}

                    </div>
                </>
            )}

        </div>
    );
}