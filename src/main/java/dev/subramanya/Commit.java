package dev.subramanya;



import java.util.Map;

public class Commit {
    public String id;
    public String message;
    public String timestamp;
    public Map<String, String> files; // path → blob hash

    public Commit() {} // for Jackson

    public Commit(String id, String message, String timestamp, Map<String, String> files) {
        this.id = id;
        this.message = message;
        this.timestamp = timestamp;
        this.files = files;
    }
}
