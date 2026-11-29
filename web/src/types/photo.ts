import type { FileEntry } from './file';

export interface PhotoGallery {

    path: string;

    albums: FileEntry[];

    photos: FileEntry[];
}