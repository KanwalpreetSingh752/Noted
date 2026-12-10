import java.nio.file.Path;

public class Noted {
    public static void main(String[] args) throws Exception {
        Path storage = Path.of(System.getProperty("user.home"), ".terminal-notes", "notes.json");
        TerminalNotes app = new TerminalNotes(new NoteStore(storage), System.out, System.in);
        app.run(args);
    }
}
