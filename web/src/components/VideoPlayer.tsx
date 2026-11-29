import { useEffect, useRef, useState } from 'react';

import {
    X,
    Download,
    ChevronLeft,
    ChevronRight,
    VideoOff
} from 'lucide-react';

import { getVideoStreamUrl } from '../api/videos';

import { getDownloadUrl } from '../api/files';

import type { FileEntry } from '../types/file';

interface VideoPlayerProps {

    video: FileEntry;

    index: number;

    total: number;

    onPrevious: () => void;

    onNext: () => void;

    onClose: () => void;
}

export function VideoPlayer({
    video,
    index,
    total,
    onPrevious,
    onNext,
    onClose
}: VideoPlayerProps) {

    const dialogRef =
        useRef<HTMLDialogElement>(null);

    const videoRef =
        useRef<HTMLVideoElement>(null);

    const [failedPath, setFailedPath] =
        useState<string | null>(null);

    const failed = failedPath === video.path;

    useEffect(() => {

        const dialog = dialogRef.current;

        dialog?.showModal();

        return () => {

            dialog?.close();
        };

    }, []);

    function handleClose() {

        videoRef.current?.pause();

        onClose();
    }

    return (
        <dialog
            ref={dialogRef}
            className="video-player"
            aria-label="Video player"
            onCancel={event => {

                event.preventDefault();

                handleClose();
            }}
        >

            <header className="video-player-header">

                <strong>{video.name}</strong>

                <div className="video-player-actions">

                    <a
                        href={getDownloadUrl(video.path)}
                        className="icon-button"
                        aria-label="Download video"
                    >

                        <Download size={22} />

                    </a>

                    <button
                        type="button"
                        className="icon-button"
                        onClick={handleClose}
                        aria-label="Close player"
                    >

                        <X size={24} />

                    </button>

                </div>

            </header>

            <div className="video-player-content">

                <button
                    type="button"
                    className="video-navigation"
                    onClick={onPrevious}
                    disabled={index === 0}
                    aria-label="Previous video"
                >

                    <ChevronLeft size={30} />

                </button>

                <div className="video-player-media">

                    {failed ? (

                        <div className="video-player-error">

                            <VideoOff size={48} />

                            <h2>Video unavailable</h2>

                            <p>
                                The video could not be loaded
                                or its codec is not supported.
                            </p>

                            <button
                                type="button"
                                className="secondary-button"
                                onClick={() => setFailedPath(null)}
                            >
                                Try again
                            </button>

                            <a
                                href={getDownloadUrl(video.path)}
                                className="secondary-button"
                            >
                                Download video
                            </a>

                        </div>

                    ) : (

                        <video
                            key={video.path}
                            ref={videoRef}
                            src={getVideoStreamUrl(video.path)}
                            controls
                            preload="metadata"
                            playsInline
                            onError={() =>
                                setFailedPath(video.path)
                            }
                        />

                    )}

                </div>

                <button
                    type="button"
                    className="video-navigation"
                    onClick={onNext}
                    disabled={index === total - 1}
                    aria-label="Next video"
                >

                    <ChevronRight size={30} />

                </button>

            </div>

            <footer className="video-player-footer">

                {index + 1} / {total}

            </footer>

        </dialog>
    );
}