import type { FileEntry } from './file';

export interface VideoGallery {

    path: string;

    folders: FileEntry[];

    videos: FileEntry[];
}

export interface VideoMetadata {

    durationSeconds: number | null;

    width: number | null;

    height: number | null;

    videoCodec: string | null;

    audioCodec: string | null;

    bitRate: number | null;

    sizeBytes: number | null;
}