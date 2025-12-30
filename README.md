# mini-container

*mini-container* is a simple *CLI based container runner written in Java*.  

It behaves like a very lightweight version of Docker by running and managing OS processes, tracking them by name, capturing logs and letting you control their lifecycle from the terminal.

This project focuses on *process management, logging, and CLI design*, not full container isolation.

---

## What it does

- Start a named process “container” from a shell command
- Track running and stopped containers
- Stop containers by name
- Capture stdout and stderr into log files
- Persist container metadata on disk
  
### note:

> This is *not real containerization*.  
> It does not use namespaces, cgroups or isolation like Docker.  
> Each “container” is a normal OS process managed by Java.

---

## Features

- `run` — start a process and track it
- `stop` — stop a running container
- `list` — list all containers and their status
- `logs` — view captured logs for a container
- One container = one directory with metadata + logs
- No external dependencies

---

## How it works

```
  > Processes are started using ProcessBuilder
  > Each container is identified by a name and PID
  > Metadata is stored using Java Properties
  > Logs are streamed asynchronously from stdout and stderr
  > Process state is verified using ProcessHandle
  > Containers survive JVM restarts because metadata is persisted on disk.
```
---

## Project Structure

```
mini-container/
├─ src/main/java/
│  ├─ app/cli/
│  │  └─ Main.java
│  ├─ app/core/
│  │  ├─ Container.java
│  │  ├─ ContainerManager.java
│  │  └─ LogWriter.java
│  └─ app/utils/
│     └─ Store.java
└─ ~/.mini-container/containers/   (created at runtime)
```

Runtime data is stored here:
```
~/.mini-container/containers//
├─ metadata.properties
└─ container.log
```

---

## Requirements

- Java *11+* (Java 17 recommended)

---

## Build

From the project root:

```bash
mkdir -p target/classes
javac -d target/classes \
  src/main/java/app/cli/Main.java \
  src/main/java/app/core/*.java \
  src/main/java/app/utils/*.java
```
---

## Usage

### Start a container:
```
java -cp target/classes app.cli.Main run \
  --name web \
  --cmd "python3 -m http.server 8000"
```

### List containers
```
java -cp target/classes app.cli.Main list
```


### View logs
```
java -cp target/classes app.cli.Main logs web
```

### Stop a container
```
java -cp target/classes app.cli.Main stop web
```

---
