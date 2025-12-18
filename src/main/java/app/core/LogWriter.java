
package app.core;

import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicBoolean;




public class LogWriter implements Runnable {
    private final InputStream input;
    private final Path logFile;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(ZoneId.systemDefault());

    public LogWriter(InputStream inputStream, Path logFile) {
        this.input = inputStream;
        this.logFile = logFile;
    }


    @Override                        // []
    public void run() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input));
             BufferedWriter writer = Files.newBufferedWriter(logFile, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            String line;
            while (running.get() && (line = reader.readLine()) != null) {
                String tsLine = "[" + TS.format(Instant.now()) + "] " + line;
                writer.write(tsLine);
                writer.newLine();
                writer.flush();
            }
        } catch (IOException e) {

            try {
                Files.writeString(logFile, "[LOGWRITER ERROR] " + e.getMessage() + System.lineSeparator(),
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException ignored) {}
        }
    }

    public void stop() {
        running.set(false);
    }
}

