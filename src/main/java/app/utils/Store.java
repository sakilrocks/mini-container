
package app.utils;

import java.io.*;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Optional;




public final class Store {
    // Each container has its own directory with metadata.properties and container.log
    private Store() {}



    public static void writeMetadata(Path containerDir, Map<String,String> entries) throws IOException {
        Files.createDirectories(containerDir);
        Path meta = containerDir.resolve("metadata.properties");
        Properties p = new Properties();
        if (Files.exists(meta)) {
            try (InputStream in = Files.newInputStream(meta)) {
                p.load(in);
            }
        }
        for (Map.Entry<String,String> e : entries.entrySet()) {
            p.setProperty(e.getKey(), e.getValue());
        }
        try (OutputStream out = Files.newOutputStream(meta, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            p.store(out, "Container metadata");
        }
    }



    public static void appendMetadata(Path containerDir, Map<String,String> entries) throws IOException {
        // convenience wrapper around writeMetadata (same behavior)
        writeMetadata(containerDir, entries);
    }



    public static Map<String,String> readMetadata(Path containerDir) throws IOException {
        Path meta = containerDir.resolve("metadata.properties");
        Map<String,String> map = new HashMap<>();
        if (!Files.exists(meta)) return map;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(meta)) {
            p.load(in);
        }
        for (String name : p.stringPropertyNames()) {
            map.put(name, p.getProperty(name));
        }
        return map;
    }



    public static Optional<Long> readPid(Path containerDir) {
        try {
            Map<String,String> meta = readMetadata(containerDir);
            String pidS = meta.get("pid");
            if (pidS == null) return Optional.empty();
            return Optional.of(Long.parseLong(pidS));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

}
