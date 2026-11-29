import { useRef, useState } from 'react';

import type { ChangeEvent } from 'react';

import { useSearchParams } from 'react-router-dom';

import {
    Upload,
    Folder,
    Search,
    Film
} from 'lucide-react';

import { useVideos } from '../hooks/useVideos';

import { useUpload } from '../hooks/useUpload';

import { FileBreadcrumb } from '../components/FileBreadcrumb';

import { VideoCard } from '../components/VideoCard';

import { VideoPlayer } from '../components/VideoPlayer';

import type { FileEntry } from '../types/file';

import '../styles/applications.css';
import '../styles/files.css';
import '../styles/videos.css';

const VIDEO_ROOT = 'Videos';

export function VideosPage() {

    const [searchParams, setSearchParams] =
        useSearchParams();

    const path =
        searchParams.get('path') ?? VIDEO_ROOT;

    const { data, error, isLoading, mutate } =
        useVideos(path);

    const { enqueue } = useUpload();

    const [search, setSearch] =
        useState('');

    const [selectedPath, setSelectedPath] =
        useState<string | null>(null);

    const fileInputRef =
        useRef<HTMLInputElement>(null);

    const folders = data?.folders ?? [];

    const videos = (data?.videos ?? []).filter(
        video => video.name.toLowerCase()
            .includes(search.toLowerCase())
    );

    const selectedIndex = videos.findIndex(
        video => video.path === selectedPath
    );

    const selectedVideo = videos[selectedIndex];

    function navigateTo(directory: string) {

        const target = directory || VIDEO_ROOT;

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

        if (files.length === 0) {
            return;
        }

        enqueue(path, files);
    }

    function handleOpen(video: FileEntry) {

        setSelectedPath(video.path);
    }

    function previousVideo() {

        if (selectedIndex > 0) {

            setSelectedPath(
                videos[selectedIndex - 1].path
            );
        }
    }

    function nextVideo() {

        if (
            selectedIndex >= 0 &&
            selectedIndex < videos.length - 1
        ) {

            setSelectedPath(
                videos[selectedIndex + 1].path
            );
        }
    }

    return (
        <div className="videos-page">

            <div className="files-heading">

                <div>

                    <h1>Videos</h1>

                    <p>Your personal video library.</p>

                </div>

                <button
                    type="button"
                    className="primary-button"
                    onClick={() =>
                        fileInputRef.current?.click()
                    }
                >

                    <Upload size={18} />

                    Upload videos

                </button>

                <input
                    ref={fileInputRef}
                    type="file"
                    accept=".mp4,.m4v,.webm,.ogv"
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
                    placeholder="Search videos..."
                    aria-label="Search videos"
                    value={search}
                    onChange={event =>
                        setSearch(event.target.value)
                    }
                />

            </div>

            {isLoading && (

                <p>Loading videos...</p>

            )}

            {error && (

                <div className="file-error">

                    Could not load videos.

                    <button
                        type="button"
                        className="secondary-button"
                        onClick={() => void mutate()}
                    >

                        Try again

                    </button>

                </div>

            )}

            {folders.length > 0 && (

                <section>

                    <h2>Folders</h2>

                    <div className="video-folders-grid">

                        {folders.map(folder => (

                            <button
                                type="button"
                                key={folder.path}
                                className="video-folder-card"
                                onClick={() =>
                                    navigateTo(folder.path)
                                }
                            >

                                <Folder size={32} />

                                <strong>

                                    {folder.name}

                                </strong>

                            </button>

                        ))}

                    </div>

                </section>

            )}

            <section>

                <h2>Videos</h2>

                <div className="videos-grid">

                    {videos.map(video => (

                        <VideoCard
                            key={`${video.path}:${video.lastModified}`}
                            video={video}
                            onOpen={handleOpen}
                        />

                    ))}

                </div>

                {!isLoading &&
                    !error &&
                    videos.length === 0 && (

                    <div className="files-empty">

                        <Film size={48} />

                        <h2>No videos found</h2>

                        <p>
                            Upload videos or open a folder.
                        </p>

                    </div>

                )}

            </section>

            <p className="files-count">

                {videos.length} videos

            </p>

            {selectedVideo && (

                <VideoPlayer
                    video={selectedVideo}
                    index={selectedIndex}
                    total={videos.length}
                    onPrevious={previousVideo}
                    onNext={nextVideo}
                    onClose={() => setSelectedPath(null)}
                />

            )}

        </div>
    );
}