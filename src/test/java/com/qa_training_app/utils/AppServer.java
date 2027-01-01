package com.qa_training_app.utils;

import com.qa_training_app.config.Config;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/** Starts and stops the application under test. A running shared instance is reused and left running. */
public final class AppServer implements AutoCloseable {

    private static final Path APP_FOLDER = Path.of("app").toAbsolutePath();
    private static final int MAX_WAIT_SECONDS = 90;
    private static final AppServer SHARED = new AppServer(Config.baseUrl(), "app.log");

    private final String baseUrl;
    private final Path logFile;
    private Process process;

    private AppServer(String baseUrl, String logFile) {
        this.baseUrl = baseUrl;
        this.logFile = Path.of("target", logFile).toAbsolutePath();
    }

    public static void start() throws Exception {
        SHARED.launch();
    }

    public static void stop() {
        SHARED.close();
    }

    private synchronized void launch() throws Exception {
        if ((process != null && process.isAlive()) || isUp()) {
            return;
        }
        Files.createDirectories(logFile.getParent());
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();

        // Runs inside the app folder so that Spring Boot finds application.yml.
        ProcessBuilder builder = new ProcessBuilder(java, "-jar", applicationJar().toString())
                .directory(APP_FOLDER.toFile())
                .redirectErrorStream(true)
                .redirectOutput(logFile.toFile());
        process = builder.start();
        Process started = process;
        Runtime.getRuntime().addShutdownHook(new Thread(started::destroy));

        try {
            for (int second = 0; second < MAX_WAIT_SECONDS; second++) {
                if (!process.isAlive()) {
                    throw new IllegalStateException("The app stopped while starting. Read " + logFile);
                }
                if (isUp()) {
                    return;
                }
                Thread.sleep(1000);
            }
            throw new IllegalStateException("No answer at " + baseUrl + " after " + MAX_WAIT_SECONDS
                    + " seconds. Read " + logFile);
        } catch (Exception error) {
            close();
            throw error;
        }
    }

    @Override
    public synchronized void close() {
        if (process == null || !process.isAlive()) {
            return;
        }
        process.destroy();
        try {
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
        } catch (InterruptedException e) {
            process.destroyForcibly();
            Thread.currentThread().interrupt();
        }
    }

    static Path applicationJar() throws IOException {
        try (Stream<Path> files = Files.list(APP_FOLDER)) {
            List<Path> jars = files.filter(f -> f.toString().endsWith(".jar")).toList();
            if (jars.size() != 1) {
                throw new IllegalStateException(
                        "Expected exactly one .jar in " + APP_FOLDER + " but found " + jars.size());
            }
            return jars.get(0);
        }
    }

    /** Any HTTP response counts, because the root path returns 404. */
    private boolean isUp() throws InterruptedException {
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl))
                    .timeout(Duration.ofSeconds(5)).build();
            client.send(request, HttpResponse.BodyHandlers.discarding());
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
