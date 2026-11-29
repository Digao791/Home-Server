import { useState } from 'react';

import { ImageOff } from 'lucide-react';

import { getThumbnailUrl } from '../api/photos';

import type { FileEntry } from '../types/file';

interface PhotoCardProps {

    photo: FileEntry;

    onOpen: (photo: FileEntry) => void;
}

export function PhotoCard({
    photo,
    onOpen
}: PhotoCardProps) {

    const [failed, setFailed] = useState(false);

    return (
        <button
            className="photo-card"
            onClick={() => onOpen(photo)}
        >

            <div className="photo-card-preview">

                {failed ? (

                    <div className="photo-placeholder">

                        <ImageOff size={32} />

                        <span>Preview unavailable</span>

                    </div>

                ) : (

                    <img
                        src={getThumbnailUrl(photo.path)}
                        alt={photo.name}
                        loading="lazy"
                        decoding="async"
                        onError={() => setFailed(true)}
                    />

                )}

            </div>

            <span className="photo-card-name">

                {photo.name}

            </span>

        </button>
    );
}