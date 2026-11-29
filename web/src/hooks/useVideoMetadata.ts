import useSWR from 'swr';

import { getVideoMetadata } from '../api/videos';

export function useVideoMetadata(
    path: string | null,
    lastModified: string
) {

    return useSWR(

        path
            ? ['/api/videos/metadata', path, lastModified]
            : null,

        () => getVideoMetadata(path!),

        {
            revalidateOnFocus: false,
            revalidateOnReconnect: false,
            errorRetryCount: 0
        }
    );
}