import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class NoteStore {
    private final Path file;
    private final Map<String, Note> notes;

    public NoteStore(Path file) throws IOException {
        this.file = file;
        this.notes = new LinkedHashMap<>();
        load();
    }

    public synchronized Note add(String title, String content) throws IOException {
        Note note = Note.create(validateTitle(title), content == null ? "" : content);
        notes.put(note.getId(), note);
        save();
        return note;
    }

    public synchronized boolean edit(String id, String title, String content) throws IOException {
        Note note = findByIdPrefix(id);
        if (note == null) return false;
        note.update(validateTitle(title), content == null ? "" : content);
        save();
        return true;
    }

    public synchronized boolean delete(String id) throws IOException {
        Note note = findByIdPrefix(id);
        if (note == null) return false;
        notes.remove(note.getId());
        save();
        return true;
    }

    public synchronized Note find(String id) {
        return findByIdPrefix(id);
    }

    public synchronized List<Note> list() {
        List<Note> result = new ArrayList<>(notes.values());
        result.sort(Comparator.comparing(Note::getUpdatedAt).reversed());
        return result;
    }

    public synchronized List<Note> search(String query) {
        String needle = query.toLowerCase(Locale.ROOT);
        List<Note> result = new ArrayList<>();
        for (Note note : notes.values()) {
            if (note.getTitle().toLowerCase(Locale.ROOT).contains(needle)
                    || note.getContent().toLowerCase(Locale.ROOT).contains(needle)) {
                result.add(note);
            }
        }
        result.sort(Comparator.comparing(Note::getUpdatedAt).reversed());
        return result;
    }

    public Path getFile() { return file; }

    private Note findByIdPrefix(String id) {
        if (id == null || id.trim().isEmpty()) return null;
        String needle = id.trim();
        Note exact = notes.get(needle);
        if (exact != null) return exact;
        Note match = null;
        for (Note note : notes.values()) {
            if (note.getId().startsWith(needle)) {
                if (match != null) return null;
                match = note;
            }
        }
        return match;
    }

    private String validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Title cannot be empty.");
        return title.trim();
    }

    private void load() throws IOException {
        if (!Files.exists(file)) return;
        String json = Files.readString(file, StandardCharsets.UTF_8);
        if (json.trim().isEmpty()) return;
        JsonArrayReader reader = new JsonArrayReader(json);
        reader.load(notes);
    }

    private void save() throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        String json = encodeJson();
        Path temp = Files.createTempFile(file.toAbsolutePath().getParent(), "notes-", ".tmp");
        Files.writeString(temp, json, StandardCharsets.UTF_8);
        try {
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private String encodeJson() {
        StringBuilder out = new StringBuilder("[");
        boolean first = true;
        for (Note note : list()) {
            if (!first) out.append(',');
            first = false;
            out.append("{")
                    .append("\"id\":").append(quote(note.getId())).append(',')
                    .append("\"title\":").append(quote(note.getTitle())).append(',')
                    .append("\"content\":").append(quote(note.getContent())).append(',')
                    .append("\"createdAt\":").append(quote(note.getCreatedAt().toString())).append(',')
                    .append("\"updatedAt\":").append(quote(note.getUpdatedAt().toString()))
                    .append('}');
        }
        return out.append(']').toString();
    }

    private static String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
                }
            }
        }
        return out.append('"').toString();
    }

    private static class JsonArrayReader {
        private final String text;
        private int pos;

        JsonArrayReader(String text) { this.text = text; }

        void load(Map<String, Note> notes) throws IOException {
            skip();
            if (!consume('[')) throw invalid();
            skip();
            if (consume(']')) return;
            while (pos < text.length()) {
                Map<String, String> object = readObject();
                try {
                    Note note = new Note(
                            object.get("id"),
                            object.get("title"),
                            object.get("content"),
                            Instant.parse(object.get("createdAt")),
                            Instant.parse(object.get("updatedAt")));
                    notes.put(note.getId(), note);
                } catch (RuntimeException e) {
                    throw invalid();
                }
                skip();
                if (consume(']')) return;
                if (!consume(',')) throw invalid();
            }
            throw invalid();
        }

        private Map<String, String> readObject() throws IOException {
            skip();
            if (!consume('{')) throw invalid();
            Map<String, String> values = new LinkedHashMap<>();
            skip();
            if (consume('}')) return values;
            while (pos < text.length()) {
                String key = readString();
                skip();
                if (!consume(':')) throw invalid();
                skip();
                String value = readString();
                values.put(key, value);
                skip();
                if (consume('}')) return values;
                if (!consume(',')) throw invalid();
                skip();
            }
            throw invalid();
        }

        private String readString() throws IOException {
            skip();
            if (!consume('"')) throw invalid();
            StringBuilder out = new StringBuilder();
            while (pos < text.length()) {
                char c = text.charAt(pos++);
                if (c == '"') return out.toString();
                if (c != '\\') {
                    out.append(c);
                    continue;
                }
                if (pos >= text.length()) throw invalid();
                char escaped = text.charAt(pos++);
                switch (escaped) {
                    case '"' -> out.append('"');
                    case '\\' -> out.append('\\');
                    case '/' -> out.append('/');
                    case 'b' -> out.append('\b');
                    case 'f' -> out.append('\f');
                    case 'n' -> out.append('\n');
                    case 'r' -> out.append('\r');
                    case 't' -> out.append('\t');
                    case 'u' -> {
                        if (pos + 4 > text.length()) throw invalid();
                        out.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
                        pos += 4;
                    }
                    default -> throw invalid();
                }
            }
            throw invalid();
        }

        private void skip() {
            while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) pos++;
        }

        private boolean consume(char expected) {
            if (pos < text.length() && text.charAt(pos) == expected) {
                pos++;
                return true;
            }
            return false;
        }

        private IOException invalid() {
            return new IOException("Invalid notes JSON in " + (pos + 1) + ".");
        }
    }
}
