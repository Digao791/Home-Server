import useSWR from 'swr';

import { getVideos } from '../api/videos';

export function useVideos(path: string) {

    return useSWR(
        ['/api/videos', path],
        () => getVideos(path),
        {
            revalidateOnFocus: true,
            errorRetryCount: 2
        }
    );
}