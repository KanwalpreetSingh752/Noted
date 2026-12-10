import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TerminalNotesTest {
    private static int failures;

    public static void main(String[] args) throws Exception {
        testCrudSearchAndPersistence();
        testJsonRoundTrip();
        testExport();
        if (failures > 0) throw new AssertionError(failures + " test(s) failed");
        System.out.println("All TerminalNotesTest tests passed.");
    }

    private static void testCrudSearchAndPersistence() throws Exception {
        Path file = Files.createTempFile("terminal-notes-", ".json");
        NoteStore first = new NoteStore(file);
        Note note = first.add("Resume draft", "Java and JSON practice");
        require(first.find(note.getId()).getTitle().equals("Resume draft"), "add/find");
        require(first.search("java").size() == 1, "case-insensitive search");
        require(first.edit(note.getId().substring(0, 8), "Final draft", "Updated"), "edit");
        NoteStore reloaded = new NoteStore(file);
        require(reloaded.find(note.getId()).getContent().equals("Updated"), "persistence");
        require(reloaded.delete(note.getId()), "delete");
        require(reloaded.list().isEmpty(), "deleted list");
    }

    private static void testJsonRoundTrip() throws Exception {
        Path file = Files.createTempFile("terminal-notes-roundtrip-", ".json");
        NoteStore store = new NoteStore(file);
        store.add("Quotes \"and\" slash\\", "line1\nline2\tend");
        NoteStore reloaded = new NoteStore(file);
        List<Note> notes = reloaded.list();
        require(notes.size() == 1, "JSON one note");
        require(notes.get(0).getTitle().equals("Quotes \"and\" slash\\"), "JSON title escaping");
        require(notes.get(0).getContent().equals("line1\nline2\tend"), "JSON content escaping");
    }

    private static void testExport() throws Exception {
        Path file = Files.createTempFile("terminal-notes-export-", ".json");
        Path destination = Files.createTempDirectory("terminal-notes-").resolve("export.txt");
        NoteStore store = new NoteStore(file);
        store.add("Exported", "Hello world");
        java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
        TerminalNotes app = new TerminalNotes(store, new java.io.PrintStream(output),
                new java.io.ByteArrayInputStream(new byte[0]));
        app.run(new String[]{"export", "all", destination.toString()});
        String exported = Files.readString(destination, StandardCharsets.UTF_8);
        require(exported.contains("Title: Exported"), "export title");
        require(exported.contains("Hello world"), "export content");
    }

    private static void require(boolean condition, String name) {
        if (!condition) {
            failures++;
            System.err.println("FAIL: " + name);
        }
    }
}
