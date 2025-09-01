package dev.subramanya;



import java.nio.file.*;
import java.security.MessageDigest;

public class GitUtils {
    public static String sha1(byte[] input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] hashBytes = md.digest(input);
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    public static void writeFile(Path path, byte[] content) throws Exception {
        Files.createDirectories(path.getParent());
        Files.write(path, content);
    }

    public static byte[] readFile(Path path) throws Exception {
        return Files.readAllBytes(path);
    }
}
