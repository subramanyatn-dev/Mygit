package dev.subramanya;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Option;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.Callable;

@Command(
        name = "mygit",
        description = "Mini Git-like version control",
        subcommands = {
                Main.Init.class,
                Main.Add.class,
                Main.CommitCmd.class,
                Main.Log.class,
                Main.Revert.class
        },
        mixinStandardHelpOptions = true
)
public class Main implements Runnable {
    public static void main(String[] args) {
        int code = new CommandLine(new Main()).execute(args);
        System.exit(code);
    }

    @Override public void run() {
        new CommandLine(this).usage(System.out);
    }

    // === init ===
    @Command(name = "init", description = "Initialize repo")
    static class Init implements Callable<Integer> {
        @Override public Integer call() {
            try {
                Repo.init();
                System.out.println("Initialized empty mygit repo in " + Repo.gitDir.toAbsolutePath());
                return 0;
            } catch (Exception e) { e.printStackTrace(); return 1; }
        }
    }

    // === add ===
    @Command(name = "add", description = "Add file to staging")
    static class Add implements Callable<Integer> {
        @Parameters(index = "0", description = "File to add") Path file;

        @Override public Integer call() {
            try {
                byte[] content = Files.readAllBytes(file);
                String hash = GitUtils.sha1(content);

                Path blobPath = Repo.objectsDir.resolve(hash);
                if (!Files.exists(blobPath)) GitUtils.writeFile(blobPath, content);

                Map<String,String> index = FileIndex.load();
                index.put(file.toString(), hash);
                FileIndex.save(index);

                System.out.println("Staged " + file + " (hash=" + hash + ")");
                return 0;
            } catch (Exception e) { e.printStackTrace(); return 1; }
        }
    }

    // === commit ===
    @Command(name = "commit", description = "Commit staged files")
    static class CommitCmd implements Callable<Integer> {
        @Option(names={"-m","--message"}, required=true) String message;

        @Override public Integer call() {
            try {
                Map<String,String> index = FileIndex.load();
                if (index.isEmpty()) {
                    System.out.println("Nothing to commit!");
                    return 0;
                }

                long nextId = Files.list(Repo.commitsDir).count() + 1;
                String commitId = String.valueOf(nextId);

                Commit commit = new Commit(commitId, message, new Date().toString(), index);

                Path commitFile = Repo.commitsDir.resolve(commitId + ".json");
                ObjectMapper mapper = new ObjectMapper();
                mapper.writerWithDefaultPrettyPrinter().writeValue(commitFile.toFile(), commit);

                System.out.println("Committed as " + commitId + " with message: " + message);

                FileIndex.save(new HashMap<>()); // clear staging

                return 0;
            } catch (Exception e) { e.printStackTrace(); return 1; }
        }
    }

    // === log ===
    @Command(name = "log", description = "Show commit history")
    static class Log implements Callable<Integer> {
        @Override public Integer call() {
            try {
                ObjectMapper mapper = new ObjectMapper();
                Files.list(Repo.commitsDir)
                        .sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Commit c = mapper.readValue(path.toFile(), Commit.class);
                                System.out.println("Commit " + c.id + ": " + c.message + " (" + c.timestamp + ")");
                            } catch (Exception e) { e.printStackTrace(); }
                        });
                return 0;
            } catch (Exception e) { e.printStackTrace(); return 1; }
        }
    }

    // === revert (safer) ===
    // === revert (safe) ===
    @Command(name = "revert", description = "Revert to a commit snapshot")
    static class Revert implements Callable<Integer> {
        @Parameters(index="0", description="Commit ID to revert") String id;

        @Override public Integer call() {
            try {
                Path commitFile = Repo.commitsDir.resolve(id + ".json");
                if (!Files.exists(commitFile)) {
                    System.out.println("Commit not found: " + id);
                    return 1;
                }

                ObjectMapper mapper = new ObjectMapper();
                Commit commit = mapper.readValue(commitFile.toFile(), Commit.class);

                // 1. validate blobs exist
                for (var entry : commit.files.entrySet()) {
                    String hash = entry.getValue();
                    Path blobPath = Repo.objectsDir.resolve(hash);
                    if (!Files.exists(blobPath)) {
                        System.out.println("Error: missing blob " + hash + ". Aborting revert.");
                        return 1;
                    }
                }

                // 2. delete everything EXCEPT the .mygit directory
                Path root = Path.of(".").toAbsolutePath().normalize();
                Files.walk(root)
                        .filter(Files::isRegularFile)
                        .filter(p -> !p.toAbsolutePath().startsWith(Repo.gitDir.toAbsolutePath())) // <-- SKIP .mygit
                        .forEach(p -> {
                            try { Files.delete(p); } catch(Exception ignored) {}
                        });

                // 3. restore files from commit snapshot
                for (var entry : commit.files.entrySet()) {
                    String path = entry.getKey();
                    String hash = entry.getValue();
                    byte[] content = GitUtils.readFile(Repo.objectsDir.resolve(hash));
                    GitUtils.writeFile(Path.of(path), content);
                }

                System.out.println("Reverted to commit " + commit.id + ": " + commit.message);
                return 0;
            } catch (Exception e) { e.printStackTrace(); return 1; }
        }
    }

}
