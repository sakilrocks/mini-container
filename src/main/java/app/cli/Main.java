
package app.cli;


import app.core.ContainerManager;



public class Main {
    private static void printUsage() {
        System.out.println("Usage: ");
        System.out.println("  java -cp target/classes app.cli.Main run --name <name> --cmd \"<command>\"");
        System.out.println("  java -cp target/classes app.cli.Main stop <name>");
        System.out.println("  java -cp target/classes app.cli.Main list");
        System.out.println("  java -cp target/classes app.cli.Main logs <name>");
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }


        String cmd = args[0];
        try {
            ContainerManager manager = ContainerManager.getInstance();

            switch (cmd) {
                case "run" -> {
                    String name = null;
                    String command = null;
                    for (int i = 1; i < args.length; i++) {
                        switch (args[i]) {
                            case "--name" -> { if (i + 1 < args.length) name = args[++i]; }
                            case "--cmd"  -> { if (i + 1 < args.length) command = args[++i]; }
                            default -> {}
                        }
                    }
                    if (name == null || command == null) {
                        System.out.println("run requires --name and --cmd");
                        return;
                    }
                    manager.startContainer(name, command);
                }
                case "stop" -> {
                    if (args.length < 2) {
                        System.out.println("stop requires container name");
                        return;
                    }
                    manager.stopContainer(args[1]);
                }
                case "list" -> manager.listContainers();
                case "logs" -> {
                    if (args.length < 2) {
                        System.out.println("logs requires container name");
                        return;
                    }
                    manager.printLogs(args[1]);
                }
                default -> {
                    System.out.println("unknown command: " + cmd);
                    printUsage();
                }
            }
            
        } catch (Exception e) {
            System.err.println("error: " + e.getMessage());
            e.printStackTrace(System.err);
        }
    }

}