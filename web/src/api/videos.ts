import { apiRequest } from './client';

import type {
    VideoGallery,
    VideoMetadata
} from '../types/video';

const BASE_URL = '/api/videos';

export function getVideos(
    path: string
): Promise<VideoGallery> {

    const params = new URLSearchParams({ path });

    return apiRequest<VideoGallery>(
        `${BASE_URL}?${params}`
    );
}

export function getVideoStreamUrl(
    path: string
): string {

    const params = new URLSearchParams({ path });

    return `${BASE_URL}/stream?${params}`;
}

export function getVideoThumbnailUrl(
    path: string
): string {

    const params = new URLSearchParams({ path });

    return `${BASE_URL}/thumbnail?${params}`;
}

export function getVideoMetadata(
    path: string
): Promise<VideoMetadata> {

    const params = new URLSearchParams({ path });

    return apiRequest<VideoMetadata>(
        `${BASE_URL}/metadata?${params}`
    );
}