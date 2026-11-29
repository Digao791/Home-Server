package com.project.home_system.services;

import com.project.home_system.config.VideoProperties;
import com.project.home_system.dto.VideoMetadataDTO;
import com.project.home_system.util.MediaCacheKey;
import com.project.home_system.util.ProcessExecutor;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
public class VideoMetadataService {

    private final VideoProperties properties;

    private final ProcessExecutor processExecutor;

    private final ObjectMapper objectMapper;

    private final Path metadataRoot;

    public VideoMetadataService(
        VideoProperties properties,
        ProcessExecutor processExecutor,
        ObjectMapper objectMapper
    ) throws IOException {

        this.properties = properties;

        this.processExecutor = processExecutor;

        this.objectMapper = objectMapper;

        this.metadataRoot = Path.of(
            properties.getMetadataDirectory()
        ).toAbsolutePath().normalize();

        Files.createDirectories(metadataRoot);
    }

    public synchronized VideoMetadataDTO getMetadata(
        Path video
    ) throws IOException, InterruptedException {

        String key = MediaCacheKey.generate(
            video,
            "video-metadata-v1"
        );

        Path cache =
            metadataRoot.resolve(key + ".json");

        if (Files.isRegularFile(cache)) {

            return objectMapper.readValue(
                Files.readString(cache),
                VideoMetadataDTO.class
            );
        }

        List<String> command = List.of(

            properties.getFfprobePath(),

            "-v", "error",

            "-show_entries",
            "stream=codec_type,codec_name,width,height:"
                + "stream_disposition=attached_pic:"
                + "format=duration,bit_rate",

            "-of", "json",

            video.toString()
        );

        String output = processExecutor.execute(
            command,
            properties.getProcessTimeoutSeconds()
        );

        JsonNode root = objectMapper.readTree(output);

        JsonNode format = root.path("format");

        Integer width = null;
        Integer height = null;

        String videoCodec = null;
        String audioCodec = null;

        for (JsonNode stream : root.path("streams")) {

            String type =
                stream.path("codec_type").asText();

            boolean attachedPicture =
                stream.path("disposition")
                    .path("attached_pic")
                    .asInt() == 1;

            if (
                "video".equals(type)
                && videoCodec == null
                && !attachedPicture
            ) {

                width = stream.path("width").asInt();

                height = stream.path("height").asInt();

                videoCodec =
                    stream.path("codec_name").asText();
            }

            if (
                "audio".equals(type)
                && audioCodec == null
            ) {

                audioCodec =
                    stream.path("codec_name").asText();
            }
        }

        VideoMetadataDTO metadata =
            new VideoMetadataDTO(

                parseDouble(format.path("duration")),

                width,

                height,

                videoCodec,

                audioCodec,

                parseLong(format.path("bit_rate")),

                Files.size(video)
            );

        Path temporary = Files.createTempFile(
            metadataRoot,
            "metadata-",
            ".json"
        );

        try {

            Files.writeString(
                temporary,
                objectMapper.writeValueAsString(metadata)
            );

            Files.move(
                temporary,
                cache,
                StandardCopyOption.REPLACE_EXISTING
            );

        } finally {

            Files.deleteIfExists(temporary);
        }

        return metadata;
    }

    private Double parseDouble(JsonNode node) {

        try {

            double value =
                Double.parseDouble(node.asText());

            return Double.isFinite(value)
                ? value
                : null;

        } catch (NumberFormatException exception) {

            return null;
        }
    }

    private Long parseLong(JsonNode node) {

        try {

            return Long.parseLong(node.asText());

        } catch (NumberFormatException exception) {

            return null;
        }
    }
}