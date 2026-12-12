import { apiRequest } from './client';

import type {
    Application,
    ApplicationRequest,
    ApplicationRuntime
} from '../types/application';

const BASE_URL = '/api/applications';

export function getApplications(): Promise<Application[]> {

    return apiRequest<Application[]>(BASE_URL);
}

export function getApplication(id: number): Promise<Application> {

    return apiRequest<Application>(`${BASE_URL}/${id}`);
}

export function createApplication(
    request: ApplicationRequest
): Promise<Application> {

    return apiRequest<Application>(BASE_URL, {
        method: 'POST',
        body: JSON.stringify(request)
    });
}

export function updateApplication(
    id: number,
    request: ApplicationRequest
): Promise<Application> {

    return apiRequest<Application>(`${BASE_URL}/${id}`, {
        method: 'PUT',
        body: JSON.stringify(request)
    });
}

export function deleteApplication(id: number): Promise<void> {

    return apiRequest<void>(`${BASE_URL}/${id}`, {
        method: 'DELETE'
    });
}

export function getApplicationRuntime(id: number): Promise<ApplicationRuntime> {
    return apiRequest<ApplicationRuntime>(`${BASE_URL}/${id}/runtime`);
}

export function startApplication(id: number): Promise<void> {
    return apiRequest<void>(`${BASE_URL}/${id}/start`, { method: 'POST' });
}

export function stopApplication(id: number): Promise<void> {
    return apiRequest<void>(`${BASE_URL}/${id}/stop`, { method: 'POST' });
}