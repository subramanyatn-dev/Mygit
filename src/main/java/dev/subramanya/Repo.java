package dev.subramanya;


import java.io.IOException;
import java.nio.file.*;

public class Repo {
    public static Path gitDir = Path.of(".mygit");
    public static Path objectsDir = gitDir.resolve("objects");
    public static Path commitsDir = gitDir.resolve("commits");
    public static Path indexFile = gitDir.resolve("index.json");

    public static void init() throws IOException {
        Files.createDirectories(objectsDir);
        Files.createDirectories(commitsDir);
        if (!Files.exists(indexFile)) {
            Files.writeString(indexFile, "{}"); // empty staging area
        }
    }
}

