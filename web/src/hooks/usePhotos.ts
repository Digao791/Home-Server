import useSWR from 'swr';

import { getPhotos } from '../api/photos';

export function usePhotos(path: string) {

    return useSWR(
        ['/api/photos', path],
        () => getPhotos(path),
        {
            revalidateOnFocus: true,
            errorRetryCount: 2
        }
    );
}