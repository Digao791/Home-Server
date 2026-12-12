import { useState } from 'react';
import {
    Server,
    Wallet,
    Radar,
    Database,
    Code,
    ExternalLink,
    Pencil,
    Trash2,
    Play,
    Square,
    LoaderCircle
} from 'lucide-react';

import type { LucideIcon } from 'lucide-react';

import type {
    Application,
    RuntimeState
} from '../types/application';

import { ApiError } from '../api/client';
import {
    startApplication,
    stopApplication
} from '../api/applications';
import { useApplicationRuntime } from '../hooks/useApplicationRuntime';

type RuntimeAction = 'start' | 'stop';

const runtimeLabels: Record<RuntimeState, string> = {
    NO_IMAGE: 'No container',
    NOT_CREATED: 'Not created',
    STOPPED: 'Stopped',
    PARTIAL: 'Partial',
    RUNNING: 'Running'
};

interface ApplicationCardProps {
    application: Application;
    onEdit?: (application: Application) => void;
    onDelete?: (application: Application) => void;
}

const icons: Record<string, LucideIcon> = {
    server: Server,
    wallet: Wallet,
    radar: Radar,
    database: Database,
    code: Code
};

function getSafeUrl(value: string): string | null {

    try {
        const url = new URL(value);

        return ['http:', 'https:'].includes(url.protocol)
            ? url.href
            : null;

    } catch {
        return null;
    }
}

export function ApplicationCard({
    application,
    onEdit,
    onDelete
}: ApplicationCardProps) {

    const Icon = icons[application.icon ?? 'server'] ?? Server;

    const safeUrl = getSafeUrl(application.url);

    const { data: runtime, mutate: refreshRuntime } =
    useApplicationRuntime(application.id, Boolean(application.image));

    const [pending, setPending] = useState<RuntimeAction | null>(null);
    const [runtimeError, setRuntimeError] = useState<string | null>(null);

    const state = runtime?.state;
    const canStart = state === 'STOPPED' || state === 'PARTIAL';
    const canStop = state === 'RUNNING' || state === 'PARTIAL';

    async function handleRuntime(action: RuntimeAction) {

        setPending(action);
        setRuntimeError(null);

        try {
            await (action === 'start' ? startApplication : stopApplication)(
                application.id
            );
        } catch (exception) {
            setRuntimeError(
                exception instanceof ApiError && exception.status === 403
                    ? 'Containers are not managed by Home-System.'
                    : `Could not ${action} application.`
            );
            
        } finally {
            setPending(null);
            await refreshRuntime();
        }
    }

    return (
        <article className="application-card">

            <div className="application-card-header">

                <div className="application-icon">
                    <Icon size={26} />
                </div>

                {state ? (
                    <span className={`application-status runtime-${state.toLowerCase()}`}>
                        {runtimeLabels[state]}
                        {state === 'PARTIAL' && ` ${runtime.running}/${runtime.total}`}
                    </span>
                ) : (
                    <span className={
                        application.enabled
                            ? 'application-status enabled'
                            : 'application-status disabled'
                    }>
                        {application.enabled ? 'Enabled' : 'Disabled'}
                    </span>
                )}

            </div>

            <h3>{application.name}</h3>

            <p className="application-description">
                {application.description || 'No description'}
            </p>

            <span className="application-url">
                {application.url}
            </span>

            <div className="application-card-footer">

                {application.enabled && safeUrl ? (
                    <a
                        href={safeUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="application-link"
                    >
                        Open application
                        <ExternalLink size={14} />
                    </a>
                ) : (
                    <span className="application-url">
                        Unavailable
                    </span>
                )}

                

                <div className="application-actions">
                    {canStart && (
                        <button
                            className="icon-button"
                            aria-label={`Start ${application.name}`}
                            disabled={pending !== null}
                            onClick={() => void handleRuntime('start')}
                        >
                            {pending === 'start'
                                ? <LoaderCircle size={18} className="application-spin" />
                                : <Play size={18} />}
                        </button>
                    )}

                    {canStop && (
                        <button
                            className="icon-button"
                            aria-label={`Stop ${application.name}`}
                            disabled={pending !== null}
                            onClick={() => void handleRuntime('stop')}
                        >
                            {pending === 'stop'
                                ? <LoaderCircle size={18} className="application-spin" />
                                : <Square size={18} />}
                        </button>
                    )}

                    {onEdit && (
                        <button
                            className="icon-button"
                            aria-label={`Edit ${application.name}`}
                            onClick={() => onEdit(application)}
                        >
                            <Pencil size={18} />
                        </button>
                    )}

                    {onDelete && (
                        <button
                            className="icon-button danger"
                            aria-label={`Delete ${application.name}`}
                            onClick={() => onDelete(application)}
                        >
                            <Trash2 size={18} />
                        </button>
                    )}

                </div>
                
            </div>

            {runtimeError && (
                <p role="alert" className="application-error">
                    {runtimeError}
                </p>
            )}

        </article>
    );
}