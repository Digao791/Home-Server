package com.project.home_system.util;

public final class ApplicationImages {

    private ApplicationImages() {}

    public static String projectOf(String image) {
        String lastSegment = image.substring(image.lastIndexOf('/') + 1);
        int colon = lastSegment.indexOf(':');
        String name = colon >= 0 ? lastSegment.substring(0, colon) : lastSegment;
        return name.replaceFirst("-(web|api)$", "");
    }
}