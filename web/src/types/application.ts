export interface ApplicationRequest {
    name: string;
    description: string | null;
    url: string;
    healthCheckUrl: string | null;
    icon: string | null;
    image: string | null;
    enabled: boolean;
}

export interface Application extends ApplicationRequest{
    id: number;
    createdAt: string;
    updatedAt: string;
}

export type RuntimeState =
    | 'NO_IMAGE' | 'NOT_CREATED' | 'STOPPED' | 'PARTIAL' | 'RUNNING';

export interface ApplicationRuntime {
    applicationId: number;
    state: RuntimeState;
    running: number;
    total: number;
}