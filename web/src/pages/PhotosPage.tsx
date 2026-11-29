import { useRef, useState } from 'react';

import type { ChangeEvent } from 'react';

import { useSearchParams } from 'react-router-dom';

import {
    Upload,
    Folder,
    Search,
    Image
} from 'lucide-react';

import { usePhotos } from '../hooks/usePhotos';

import { useUpload } from '../hooks/useUpload';

import { FileBreadcrumb } from '../components/FileBreadcrumb';

import { PhotoCard } from '../components/PhotoCard';

import { PhotoViewer } from '../components/PhotoViewer';

import type { FileEntry } from '../types/file';

import '../styles/applications.css';
import '../styles/files.css';
import '../styles/photos.css';

export function PhotosPage() {

    const [searchParams, setSearchParams] =
        useSearchParams();

    const path =
        searchParams.get('path') ?? 'Photos';

    const { data, error, isLoading, mutate } =
        usePhotos(path);

    const { enqueue } = useUpload();

    const [search, setSearch] = useState('');

    const [selectedPath, setSelectedPath] =
        useState<string | null>(null);

    const fileInputRef =
        useRef<HTMLInputElement>(null);

    const photos = (data?.photos ?? []).filter(
        photo => photo.name.toLowerCase()
            .includes(search.toLowerCase())
    );

    const selectedIndex = photos.findIndex(
        photo => photo.path === selectedPath
    );

    const selectedPhoto = photos[selectedIndex];

    console.log('Photo Gallery Response:', data);
    function navigateTo(directory: string) {

        const target = directory || 'Photos';

        setSearch('');

        setSelectedPath(null);

        setSearchParams({ path: target });
    }

    function handleUpload(
        event: ChangeEvent<HTMLInputElement>
    ) {

        const files = Array.from(
            event.target.files ?? []
        );

        event.target.value = '';

        enqueue(path, files);
    }

    function handleOpen(photo: FileEntry) {

        setSelectedPath(photo.path);
    }

    function previousPhoto() {

        if (selectedIndex > 0) {

            setSelectedPath(
                photos[selectedIndex - 1].path
            );
        }
    }

    function nextPhoto() {

        if (selectedIndex < photos.length - 1) {

            setSelectedPath(
                photos[selectedIndex + 1].path
            );
        }
    }

    return (
        <div className="photos-page">

            <div className="files-heading">

                <div>

                    <h1>Photos</h1>

                    <p>Your personal photo gallery.</p>

                </div>

                <button
                    className="primary-button"
                    onClick={() =>
                        fileInputRef.current?.click()
                    }
                >

                    <Upload size={18} />

                    Upload photos

                </button>

                <input
                    ref={fileInputRef}
                    type="file"
                    accept="image/jpeg,image/png,image/gif"
                    multiple
                    hidden
                    onChange={handleUpload}
                />

            </div>

            <FileBreadcrumb
                path={path}
                onNavigate={navigateTo}
            />

            <div className="file-search">

                <Search size={18} />

                <input
                    placeholder="Search photos..."
                    aria-label="Search photos"
                    value={search}
                    onChange={event =>
                        setSearch(event.target.value)
                    }
                />

            </div>

            {isLoading && <p>Loading photos...</p>}

            {error && (

                <div className="file-error">

                    Could not load gallery.

                    <button
                        className="secondary-button"
                        onClick={() => void mutate()}
                    >
                        Try again
                    </button>

                </div>
            )}

            {!!data?.albums.length && (

                <section>

                    <h2>Albums</h2>

                    <div className="albums-grid">

                        {data.albums.map(album => (

                            <button
                                key={album.path}
                                className="album-card"
                                onClick={() =>
                                    navigateTo(album.path)
                                }
                            >

                                <Folder size={32} />

                                <strong>
                                    {album.name}
                                </strong>

                            </button>

                        ))}

                    </div>

                </section>
            )}

            <section>

                <h2>Photos</h2>

                <div className="photos-grid">

                    {photos.map(photo => (

                        <PhotoCard
                            key={`${photo.path}:${photo.lastModified}`}
                            photo={photo}
                            onOpen={handleOpen}
                        />

                    ))}

                </div>

                {!isLoading && !error &&
                    photos.length === 0 && (

                    <div className="files-empty">

                        <Image size={48} />

                        <h2>No photos found</h2>

                        <p>Upload photos or open an album.</p>

                    </div>
                )}

            </section>

            <p className="files-count">

                {photos.length} photos

            </p>

            {selectedPhoto && (

                <PhotoViewer
                    photo={selectedPhoto}
                    index={selectedIndex}
                    total={photos.length}
                    onPrevious={previousPhoto}
                    onNext={nextPhoto}
                    onClose={() => setSelectedPath(null)}
                />

            )}

        </div>
    );
}