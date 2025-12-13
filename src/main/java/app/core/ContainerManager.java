
package app.core;

import app.utils.Store;



import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ContainerManager {
    private static final ContainerManager INSTANCE = new ContainerManager();
    private static final Path BASE_DIR = Paths.get(System.getProperty("user.home"), ".mini-container", "containers");



    // in memory map for currently started processes in this jvm
    private final Map<String, Process> runningProcesses = new ConcurrentHashMap<>();

    private ContainerManager() {
        try {
            Files.createDirectories(BASE_DIR);
        } catch (IOException e) {
            throw new RuntimeException("Cannot create base directory: " + BASE_DIR + " - " + e.getMessage(), e);
        }
    }

    public static ContainerManager getInstance() {
        return INSTANCE;
    }

    private Path containerDir(String name) {
        return BASE_DIR.resolve(name);
    }

    public void startContainer(String name, String command) throws Exception {
        Path dir = containerDir(name);
        if (Files.exists(dir)) {

            // ff metadata exists and process is alive, reject
            Optional<Long> existingPid = Store.readPid(dir);
            if (existingPid.isPresent() && ProcessHandle.of(existingPid.get()).map(ProcessHandle::isAlive).orElse(false)) {
                throw new Exception("A container named '" + name + "' is already running (pid " + existingPid.get() + ")");
            }
        } else {
            Files.createDirectories(dir);
        }

        ProcessBuilder pb;
        if (isWindows()) {
            pb = new ProcessBuilder("cmd", "/c", command);
        } else {
            pb = new ProcessBuilder("sh", "-c", command);
        }
        pb.directory(Paths.get(".").toFile());
        pb.redirectInput(ProcessBuilder.Redirect.PIPE);


        Process process = pb.start();
        long pid = process.pid();
        String id = UUID.randomUUID().toString().substring(0,8);
        Instant start = Instant.now();


        // creates log file and start log writers
        Path logFile = dir.resolve("container.log");
        LogWriter stdoutWriter = new LogWriter(process.getInputStream(), logFile);
        LogWriter stderrWriter = new LogWriter(process.getErrorStream(), logFile);

        Thread t1 = new Thread(stdoutWriter, "log-stdout-" + name);
        Thread t2 = new Thread(stderrWriter, "log-stderr-" + name);
        t1.setDaemon(true);
        t2.setDaemon(true);
        t1.start();
        t2.start();


        // saves metadata
        Store.writeMetadata(dir, Map.of(
                "id", id,
                "name", name,
                "cmd", command,
                "pid", String.valueOf(pid),
                "status", "running",
                "startTime", start.toString()
        ));

        runningProcesses.put(name, process);

        System.out.println("Started container '" + name + "' (id: " + id + ", pid: " + pid + ")");
    }

    public void stopContainer(String name) throws Exception {
        Path dir = containerDir(name);
        if (!Files.exists(dir)) {
            System.out.println("No such container: " + name);
            return;
        }

        Optional<Long> pidOpt = Store.readPid(dir);
        if (pidOpt.isEmpty()) {
            System.out.println("No pid recorded for container: " + name);
            Store.writeMetadata(dir, Map.of("status","stopped"));
            return;
        }
        long pid = pidOpt.get();


        // try to stop process started in this jvm first
        Process p = runningProcesses.get(name);
        boolean destroyed = false;
        if (p != null && p.isAlive()) {
            p.destroy();
            destroyed = true;
        } else {
            // attemos to kill by ProcessHandle
            Optional<ProcessHandle> ph = ProcessHandle.of(pid);
            if (ph.isPresent() && ph.get().isAlive()) {
                ph.get().destroy();
                destroyed = true;
            }
        }


        // update metadata
        Map<String,String> meta = new HashMap<>();
        meta.put("status", "stopped");
        Store.appendMetadata(dir, meta);
        runningProcesses.remove(name);

        if (destroyed) {
            System.out.println("Stopped container '" + name + "' (pid " + pid + ")");
        } else {
            System.out.println("Container '" + name + "' not running (pid " + pid + ")");
        }
    }

    public void listContainers() throws IOException {
        if (!Files.exists(BASE_DIR)) {
            System.out.println("No containers found.");
            return;
        }
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(BASE_DIR)) {
            System.out.printf("%-16s %-8s %-8s %-20s %s%n", "NAME", "PID", "STATUS", "START", "CMD");
            for (Path cdir : ds) {
                if (!Files.isDirectory(cdir)) continue;
                Map<String,String> meta = Store.readMetadata(cdir);
                String name = meta.getOrDefault("name", cdir.getFileName().toString());
                String pid = meta.getOrDefault("pid", "-");
                String status = meta.getOrDefault("status", "unknown");
                String start = meta.getOrDefault("startTime", "-");
                String cmd = meta.getOrDefault("cmd", "-");


                // if pid present, check if alive
                if (!pid.equals("-")) {
                    try {
                        long pidLong = Long.parseLong(pid);
                        boolean alive = ProcessHandle.of(pidLong).map(ProcessHandle::isAlive).orElse(false);
                        if (alive) status = "running";
                        else if (status.equals("running")) status = "stopped";
                    } catch (NumberFormatException ignored) {}
                }

                System.out.printf("%-16s %-8s %-8s %-20s %s%n",
                        name,
                        pid,
                        status,
                        start.length() > 19 ? start.substring(0,19) : start,
                        cmd.length() > 40 ? cmd.substring(0,37) + "..." : cmd
                );
            }
        }

    }




    public void printLogs(String name) throws IOException {
        Path dir = containerDir(name);
        if (!Files.exists(dir)) {
            System.out.println("No such container: " + name);
            return;
        }
        Path logFile = dir.resolve("container.log");
        if (!Files.exists(logFile)) {
            System.out.println("No logs for container: " + name);
            return;
        }
        System.out.println("=== Logs for " + name + " ===");
        try (BufferedReader br = Files.newBufferedReader(logFile)) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        }
    }

    private boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }
}
