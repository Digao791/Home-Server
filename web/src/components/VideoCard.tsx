import { useState } from 'react';

import { Play, Film } from 'lucide-react';

import { useInView } from '../hooks/useInView';

import { useVideoMetadata } from '../hooks/useVideoMetadata';

import { getVideoThumbnailUrl } from '../api/videos';

import type { FileEntry } from '../types/file';

interface VideoCardProps {

    video: FileEntry;

    onOpen: (video: FileEntry) => void;
}

function formatDuration(
    seconds: number | null | undefined
): string {

    if (
        seconds == null ||
        !Number.isFinite(seconds) ||
        seconds < 0
    ) {
        return '';
    }

    const total = Math.floor(seconds);

    const hours = Math.floor(total / 3600);

    const minutes = Math.floor(
        (total % 3600) / 60
    );

    const remaining = total % 60;

    const mm = String(minutes).padStart(2, '0');

    const ss = String(remaining).padStart(2, '0');

    return hours > 0
        ? `${hours}:${mm}:${ss}`
        : `${mm}:${ss}`;
}

function formatResolution(
    height: number | null | undefined
): string {

    if (!height) {
        return '';
    }

    return `${height}p`;
}

function formatSize(bytes: number | null): string {

    if (bytes === null) {
        return 'Unknown size';
    }

    if (bytes === 0) {
        return '0 B';
    }

    const units = ['B', 'KiB', 'MiB', 'GiB', 'TiB'];

    const index = Math.min(
        Math.floor(Math.log(bytes) / Math.log(1024)),
        units.length - 1
    );

    return `${(bytes / Math.pow(1024, index))
        .toFixed(1)} ${units[index]}`;
}

export function VideoCard({
    video,
    onOpen
}: VideoCardProps) {

    const { ref, isVisible } =
        useInView<HTMLButtonElement>();

    const [thumbnailFailed, setThumbnailFailed] =
        useState(false);

    const { data: metadata } = useVideoMetadata(

        isVisible ? video.path : null,

        video.lastModified
    );

    const duration = formatDuration(
        metadata?.durationSeconds
    );

    const resolution = formatResolution(
        metadata?.height
    );

    return (

        <button
            ref={ref}
            type="button"
            className="video-card"
            onClick={() => onOpen(video)}
        >

            <div className="video-card-preview">

                {isVisible && !thumbnailFailed ? (

                    <img
                        src={getVideoThumbnailUrl(video.path)}
                        alt={video.name}
                        loading="lazy"
                        decoding="async"
                        onError={() =>
                            setThumbnailFailed(true)
                        }
                    />

                ) : (

                    <Film
                        className="video-background-icon"
                        size={64}
                    />

                )}

                <div className="video-play-icon">

                    <Play size={28} />

                </div>

                {duration && (

                    <span className="video-duration">

                        {duration}

                    </span>

                )}

            </div>

            <div className="video-card-info">

                <strong title={video.name}>

                    {video.name}

                </strong>

                <span>

                    {[
                        resolution,
                        formatSize(video.size)
                    ].filter(Boolean).join(' · ')}

                </span>

            </div>

        </button>
    );
}