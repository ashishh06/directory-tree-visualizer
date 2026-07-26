# dir-tree

A small CLI tool that prints a directory as an ASCII tree, similar to the Unix `tree` command.

## Build

```bash
mvn package
```

## Run

```bash
java -jar target/dir-tree.jar /path/to/project
```

## Flags

| Flag | Description |
|---|---|
| `--max-depth=N` | Limit how many levels deep the tree goes |
| `--dirs-only` | Show only directories, skip files |
| `--ignore=a,b,c` | Skip entries whose name matches any of these |

## Example

```bash
java -jar target/dir-tree.jar . --max-depth=2 --ignore=.git,target
```

```
my-project
├── src
│   ├── main
│   └── test
├── pom.xml
└── README.md
```

## Structure

```
DirTreeCli.java      CLI argument parsing, validation, entry point
DirTreePrinter.java  Recursive traversal and tree rendering
```
