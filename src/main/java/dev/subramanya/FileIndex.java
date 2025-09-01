package dev.subramanya;



import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

public class FileIndex {
    private static ObjectMapper mapper = new ObjectMapper();

    public static Map<String, String> load() throws IOException {
        if (!Files.exists(Repo.indexFile)) return new HashMap<>();
        return mapper.readValue(Repo.indexFile.toFile(), Map.class);
    }

    public static void save(Map<String, String> data) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(Repo.indexFile.toFile(), data);
    }
}
