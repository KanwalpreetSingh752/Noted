import java.time.Instant;

public class Note {
    private final String id;
    private String title;
    private String content;
    private final Instant createdAt;
    private Instant updatedAt;

    public Note(String id, String title, String content, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Note create(String title, String content) {
        Instant now = Instant.now();
        return new Note(java.util.UUID.randomUUID().toString(), title, content, now, now);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void update(String title, String content) {
        this.title = title;
        this.content = content;
        this.updatedAt = Instant.now();
    }
}
