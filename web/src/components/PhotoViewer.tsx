import { useEffect, useRef } from 'react';

import {
    X,
    ChevronLeft,
    ChevronRight,
    Download
} from 'lucide-react';

import type { FileEntry } from '../types/file';

import { getPhotoUrl } from '../api/photos';

import { getDownloadUrl } from '../api/files';

interface PhotoViewerProps {

    photo: FileEntry;

    index: number;

    total: number;

    onPrevious: () => void;

    onNext: () => void;

    onClose: () => void;
}

export function PhotoViewer({
    photo,
    index,
    total,
    onPrevious,
    onNext,
    onClose
}: PhotoViewerProps) {

    const dialogRef =
        useRef<HTMLDialogElement>(null);

    useEffect(() => {

        const dialog = dialogRef.current;

        dialog?.showModal();

        return () => {

            dialog?.close();
        };

    }, []);

    return (
        <dialog
            ref={dialogRef}
            className="photo-viewer"
            aria-label="Photo viewer"
            onCancel={event => {

                event.preventDefault();

                onClose();
            }}
            onKeyDown={event => {

                if (event.key === 'ArrowLeft') {

                    event.preventDefault();

                    onPrevious();
                }

                if (event.key === 'ArrowRight') {

                    event.preventDefault();

                    onNext();
                }
            }}
        >

            <header className="photo-viewer-header">

                <strong>{photo.name}</strong>

                <div className="photo-viewer-actions">

                    <a
                        href={getDownloadUrl(photo.path)}
                        className="icon-button"
                        aria-label="Download photo"
                    >
                        <Download size={22} />
                    </a>

                    <button
                        className="icon-button"
                        onClick={onClose}
                        aria-label="Close viewer"
                    >
                        <X size={24} />
                    </button>

                </div>

            </header>

            <div className="photo-viewer-content">

                <button
                    className="photo-navigation"
                    onClick={onPrevious}
                    disabled={index === 0}
                    aria-label="Previous photo"
                >
                    <ChevronLeft size={30} />
                </button>

                <img
                    key={photo.path}
                    src={getPhotoUrl(photo.path)}
                    alt={photo.name}
                />

                <button
                    className="photo-navigation"
                    onClick={onNext}
                    disabled={index === total - 1}
                    aria-label="Next photo"
                >
                    <ChevronRight size={30} />
                </button>

            </div>

            <footer className="photo-viewer-footer">

                {index + 1} / {total}

            </footer>

        </dialog>
    );
}