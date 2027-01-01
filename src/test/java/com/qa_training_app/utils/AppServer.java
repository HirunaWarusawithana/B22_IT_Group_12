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

/**
 * Starts and stops the application under test.
 *
 * <p>An instance that is already running is reused and left running.
 */
public final class AppServer {

    private static final String BASE_URL = Config.baseUrl();

    private static final Path APP_FOLDER = Path.of("app").toAbsolutePath();
    private static final Path LOG_FILE = Path.of("target", "app.log").toAbsolutePath();
    private static final int MAX_WAIT_SECONDS = 90;

    private static Process process;

    private AppServer() {
    }

    public static void start() throws Exception {
        if (isUp()) {
            System.out.println("Something is already running at " + BASE_URL + ", so the tests will use it.");
            return;
        }
        Files.createDirectories(LOG_FILE.getParent());
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();

        // Runs inside the app folder so that Spring Boot finds application.yml
        process = new ProcessBuilder(java, "-jar", findJar().toString())
                .directory(APP_FOLDER.toFile())
                .redirectErrorStream(true)
                .redirectOutput(LOG_FILE.toFile())
                .start();
        Runtime.getRuntime().addShutdownHook(new Thread(AppServer::stop));

        for (int second = 0; second < MAX_WAIT_SECONDS; second++) {
            if (!process.isAlive()) {
                throw new IllegalStateException("The app stopped while starting. Read " + LOG_FILE);
            }
            if (isUp()) {
                return;
            }
            Thread.sleep(1000);
        }
        stop();
        throw new IllegalStateException("No answer at " + BASE_URL + " after " + MAX_WAIT_SECONDS
                + " seconds. Check the port, and read " + LOG_FILE);
    }

    public static void stop() {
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

    public static boolean startedByTests() {
        return process != null && process.isAlive();
    }

    private static Path findJar() throws IOException {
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
    private static boolean isUp() throws InterruptedException {
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
            HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL))
                    .timeout(Duration.ofSeconds(5)).build();
            client.send(request, HttpResponse.BodyHandlers.discarding());
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
