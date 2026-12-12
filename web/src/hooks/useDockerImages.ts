import useSWR from 'swr';

import { getDockerImages } from '../api/docker';

export function useDockerImages() {
    return useSWR('/api/docker/images', getDockerImages, {
        revalidateOnFocus: false
    });
}