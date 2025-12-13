
package app.core;

import java.nio.file.Path;
import java.time.Instant;




public class Container {
    private final String name;
    private final String id;
    private final String cmd;
    private final long pid;
    private final Instant startTime;
    private String status; // running / stopped
    private final Path containerDir;


    public Container(String name, String id, String cmd, long pid, Instant startTime, String status, Path containerDir) {
        this.name = name;
        this.id = id;
        this.cmd = cmd;
        this.pid = pid;
        this.startTime = startTime;
        this.status = status;
        this.containerDir = containerDir;
    }

    public String getName() { return name; }
    public String getId() { return id; }
    public String getCmd() { return cmd; }
    public long getPid() { return pid; }
    public Instant getStartTime() { return startTime; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public Path getContainerDir() { return containerDir; }

    
}
