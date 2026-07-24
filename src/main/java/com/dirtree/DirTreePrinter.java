package com.dirtree;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Recursively traverses a directory and prints its structure as an ASCII tree,
 * using the same visual style as the Unix `tree` command.
 */
public final class DirTreePrinter {

    private final int maxDepth;
    private final boolean dirsOnly;
    private final Set<String> ignore;

    public DirTreePrinter(int maxDepth, boolean dirsOnly, Set<String> ignore) {
        this.maxDepth = maxDepth;
        this.dirsOnly = dirsOnly;
        this.ignore = ignore;
    }

    /**
     * Prints the children of {@code dir} and recurses into any subdirectories.
     *
     * @param dir          the directory whose children will be printed
     * @param prefix       the indentation string built up from parent levels
     *                     (a run of "│   " and "    " segments, one per ancestor level)
     * @param currentDepth how many levels deep this call is relative to the root
     *                     (0 = printing the root's direct children)
     */
    public void printTree(Path dir, String prefix, int currentDepth) {
        if (currentDepth >= maxDepth) {
            return;
        }

        List<Path> children = listChildren(dir);
        for (int i = 0; i < children.size(); i++) {
            boolean isLast = (i == children.size() - 1);
            printEntry(children.get(i), prefix, isLast, currentDepth);
        }
    }

    /**
     * Prints a single entry's line (choosing the "├── " or "└── " connector)
     * and recurses into it if it is a directory.
     *
     * @param child        the entry to print
     * @param prefix       indentation inherited from the parent level
     * @param isLast       whether this is the last child in its parent directory
     *                     (controls which connector and continuation bar to use)
     * @param currentDepth depth of {@code child} itself, relative to the root
     */
    private void printEntry(Path child, String prefix, boolean isLast, int currentDepth) {
        String connector = isLast ? "└── " : "├── ";
        System.out.println(prefix + connector + child.getFileName());

        if (Files.isDirectory(child)) {
            String childPrefix = prefix + (isLast ? "    " : "│   ");
            printTree(child, childPrefix, currentDepth + 1);
        }
    }

    /**
     * Lists the direct children of {@code dir}, filters out ignored/skipped
     * entries, and sorts them: directories first, then files, both alphabetically.
     */
    private List<Path> listChildren(Path dir) {
        List<Path> result = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path entry : stream) {
                if (!shouldSkip(entry)) {
                    result.add(entry);
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: cannot read directory: " + dir + " (" + e.getMessage() + ")");
        }

        result.sort(
                Comparator.comparing((Path p) -> !Files.isDirectory(p)) // directories (false) sort before files (true)
                        .thenComparing(p -> p.getFileName().toString(), String.CASE_INSENSITIVE_ORDER)
        );
        return result;
    }

    /** Returns true if an entry should be excluded: its name is in the ignore set, or it's a file under --dirs-only. */
    private boolean shouldSkip(Path entry) {
        String name = entry.getFileName().toString();
        if (ignore.contains(name)) {
            return true;
        }
        return dirsOnly && !Files.isDirectory(entry);
    }
}