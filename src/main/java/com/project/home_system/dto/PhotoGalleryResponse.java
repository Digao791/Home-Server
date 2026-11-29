package com.project.home_system.dto;

import java.util.List;

public record PhotoGalleryResponse(
    String path,
    List<FileResponse> albums,
    List<FileResponse> photos
) {
    
}
