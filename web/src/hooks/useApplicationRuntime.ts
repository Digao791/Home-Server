import useSWR from 'swr';

import { getApplicationRuntime } from '../api/applications';

export function useApplicationRuntime(id: number, hasImage: boolean) {
    return useSWR(
        hasImage ? `/api/applications/${id}/runtime` : null,
        () => getApplicationRuntime(id),
        { refreshInterval: 10000 }
    );
}