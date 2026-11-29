import { apiRequest } from './client';

import type { PhotoGallery } from '../types/photo';

const BASE_URL = '/api/photos';

export function getPhotos(
    path: string
): Promise<PhotoGallery> {

    const params = new URLSearchParams({ path });

    return apiRequest<PhotoGallery>(
        `${BASE_URL}?${params}`
    );
}

export function getThumbnailUrl(path: string): string {

    const params = new URLSearchParams({ path });

    return `${BASE_URL}/thumbnail?${params}`;
}

export function getPhotoUrl(path: string): string {

    const params = new URLSearchParams({ path });

    return `${BASE_URL}/content?${params}`;
}