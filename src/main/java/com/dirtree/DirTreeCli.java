package com.dirtree;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Command-line entry point for the directory tree tool.
 * Responsible for parsing arguments, validating the root path,
 * and kicking off the traversal via DirTreePrinter.
 */
public final class DirTreeCli {

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            System.exit(1);
        }

        Path root = Path.of(args[0]);

        if (!Files.exists(root)) {
            System.err.println("Error: path does not exist: " + root);
            System.exit(1);
        }
        if (!Files.isDirectory(root)) {
            System.err.println("Error: not a directory: " + root);
            System.exit(1);
        }

        int maxDepth = Integer.MAX_VALUE;
        boolean dirsOnly = false;
        Set<String> ignore = new HashSet<>();

        for (int i = 1; i < args.length; i++) {
            String arg = args[i];
            if (arg.startsWith("--max-depth=")) {
                maxDepth = parseMaxDepth(arg.substring("--max-depth=".length()));
            } else if (arg.equals("--dirs-only")) {
                dirsOnly = true;
            } else if (arg.startsWith("--ignore=")) {
                ignore.addAll(Arrays.asList(arg.substring("--ignore=".length()).split(",")));
            } else {
                System.err.println("Warning: unrecognized argument: " + arg);
            }
        }

        DirTreePrinter printer = new DirTreePrinter(maxDepth, dirsOnly, ignore);
        System.out.println(root.toAbsolutePath().normalize());
        printer.printTree(root, "", 0);
    }

    /**
     * Parses the numeric value of --max-depth. Exits with an error message
     * if the value is not a valid integer.
     */
    private static int parseMaxDepth(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            System.err.println("Error: invalid --max-depth value: " + value);
            System.exit(1);
            return -1; // unreachable, keeps compiler happy
        }
    }

    private static void printUsage() {
        System.err.println("Usage: java -jar dir-tree.jar <path> [--max-depth=N] [--dirs-only] [--ignore=a,b,c]");
    }
}