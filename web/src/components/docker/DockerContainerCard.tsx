import { useState } from "react";

import {
    Container,
    Play,
    Square,
    RefreshCw,
    ShieldCheck,
    Lock,
    LoaderCircle
} from "lucide-react";

import type {
    DockerContainer,
    DockerAction
} from "../../types/docker";

interface DockerContainerCardProps {

    container: DockerContainer;

    onAction: (
        id: string,
        action: DockerAction
    ) => Promise<void>;
}

export default function DockerContainerCard({
    container,
    onAction
}: DockerContainerCardProps) {

    const [pendingAction, setPendingAction] =
        useState<DockerAction | null>(null);

    const [error, setError] =
        useState<string | null>(null);

    const name =
        container.Names?.[0]?.replace(/^\//, "") ??
        container.Id.substring(0, 12);

    const running = container.State === "running";

    const canStart = [
        "created",
        "exited"
    ].includes(container.State);

    const busy = pendingAction !== null;

    async function handleAction(action: DockerAction) {

        if (busy || !container.manageable) {
            return;
        }

        if (action === "stop" || action === "restart") {

            const confirmed = window.confirm(
                `Are you sure you want to ${action} ${name}?`
            );

            if (!confirmed) {
                return;
            }
        }

        setPendingAction(action);
        setError(null);

        try {

            await onAction(container.Id, action);

        } catch (e) {

            setError(
                e instanceof Error
                    ? e.message
                    : "Container operation failed"
            );

        } finally {

            setPendingAction(null);
        }
    }

    return (
        <article className="docker-container-card">

            <div className="docker-card-header">

                <Container size={24} />

                <div className="docker-card-title">

                    <h3>{name}</h3>

                    <span>{container.Image}</span>

                </div>

                <span
                    className={`docker-state ${container.State}`}
                >
                    {container.State}
                </span>

            </div>

            <div className="docker-card-details">

                <span>
                    ID: {container.Id.substring(0, 12)}
                </span>

                <span>
                    Status: {container.Status}
                </span>

                <span>
                    Created: {
                        new Date(
                            container.Created * 1000
                        ).toLocaleString()
                    }
                </span>

            </div>

            <div className="docker-card-actions">

                {container.protectedContainer ? (

                    <div className="docker-protection">
                        <ShieldCheck size={18} />
                        Protected system container
                    </div>

                ) : !container.manageable ? (

                    <div className="docker-protection">
                        <Lock size={18} />
                        Unmanaged container
                    </div>

                ) : (

                    <>

                        <button
                            className="docker-action start"
                            disabled={busy || !canStart}
                            onClick={() => handleAction("start")}
                        >
                            {pendingAction === "start"
                                ? <LoaderCircle size={16} className="docker-spin" />
                                : <Play size={16} />
                            }

                            Start
                        </button>

                        <button
                            className="docker-action stop"
                            disabled={busy || !running}
                            onClick={() => handleAction("stop")}
                        >
                            {pendingAction === "stop"
                                ? <LoaderCircle size={16} className="docker-spin" />
                                : <Square size={16} />
                            }

                            Stop
                        </button>

                        <button
                            className="docker-action restart"
                            disabled={busy || !running}
                            onClick={() => handleAction("restart")}
                        >
                            {pendingAction === "restart"
                                ? <LoaderCircle size={16} className="docker-spin" />
                                : <RefreshCw size={16} />
                            }

                            Restart
                        </button>

                    </>
                )}

            </div>

            {error && (
                <div className="docker-action-error" role="alert">
                    {error}
                </div>
            )}

        </article>
    );
}