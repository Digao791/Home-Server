package com.project.home_system.util;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class ProcessExecutor {

    public synchronized String execute(
        List<String> command,
        long timeoutSeconds
    ) throws IOException, InterruptedException {

        Path output = Files.createTempFile(
            "process-output-", ".log"
        );

        Process process = null;

        try {

            ProcessBuilder builder =
                new ProcessBuilder(command);

            builder.redirectErrorStream(true);

            builder.redirectOutput(output.toFile());

            process = builder.start();

            boolean finished = process.waitFor(
                timeoutSeconds,
                TimeUnit.SECONDS
            );

            if (!finished) {

                throw new IOException(
                    "Process execution timed out"
                );
            }

            if (Files.size(output) > 1024 * 1024) {

                throw new IOException(
                    "Process output exceeds limit"
                );
            }

            String result = Files.readString(output);

            if (process.exitValue() != 0) {

                throw new IOException(
                    "Process failed: " + result
                );
            }

            return result;

        } finally {

            if (process != null && process.isAlive()) {

                process.destroyForcibly();

                process.waitFor(
                    2, TimeUnit.SECONDS
                );
            }

            Files.deleteIfExists(output);
        }
    }
}