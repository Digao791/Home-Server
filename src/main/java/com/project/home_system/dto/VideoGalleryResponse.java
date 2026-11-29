package com.project.home_system.dto;

import java.util.List;

public record VideoGalleryResponse(
    String path,
    List<FileResponse> folders,
    List<FileResponse> videos
) {
    
}
