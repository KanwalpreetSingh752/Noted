import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.stream.Collectors;

public class TerminalNotes {
    private final NoteStore store;
    private final PrintStream out;
    private final Scanner input;

    public TerminalNotes(NoteStore store, PrintStream out, InputStream in) {
        this.store = store;
        this.out = out;
        this.input = new Scanner(in, StandardCharsets.UTF_8);
    }

    public void run(String[] args) throws IOException {
        if (args.length == 0) interactive();
        else dispatch(args);
    }

    private void dispatch(String[] args) throws IOException {
        String command = args[0].toLowerCase(Locale.ROOT);
        try {
            switch (command) {
                case "add" -> add(join(Arrays.copyOfRange(args, 1, args.length)), null);
                case "list" -> list();
                case "view" -> view(require(args, 1, "view"));
                case "edit" -> {
                    String id = require(args, 1, "edit");
                    String title = args.length > 2 ? join(Arrays.copyOfRange(args, 2, args.length)) : prompt("Title: ");
                    edit(id, title);
                }
                case "delete" -> delete(require(args, 1, "delete"));
                case "search" -> search(join(Arrays.copyOfRange(args, 1, args.length)));
                case "export" -> export(args);
                case "help", "--help", "-h" -> help();
                default -> {
                    out.println("Unknown command: " + args[0]);
                    help();
                }
            }
        } catch (IllegalArgumentException e) {
            out.println("Error: " + e.getMessage());
        }
    }

    private void interactive() throws IOException {
        out.println("Terminal Notes - type 'help' or 'exit'");
        while (true) {
            out.print("> ");
            if (!input.hasNextLine()) return;
            String line = input.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")) return;
            dispatch(line.split("\\s+"));
        }
    }

    private void add(String title, String content) throws IOException {
        if (title == null || title.trim().isEmpty()) title = prompt("Title: ");
        if (content == null) content = readMultiline("Content (finish with a line containing only .):");
        Note note = store.add(title, content);
        out.println("Added note " + note.getId().substring(0, 8));
    }

    private void list() {
        List<Note> notes = store.list();
        if (notes.isEmpty()) {
            out.println("No notes.");
            return;
        }
        for (Note note : notes) {
            out.printf("%s  %-30.30s  %s%n",
                    note.getId().substring(0, 8),
                    note.getTitle(),
                    note.getUpdatedAt());
        }
    }

    private void view(String id) {
        Note note = store.find(id);
        if (note == null) {
            out.println("Note not found or ID is ambiguous.");
            return;
        }
        out.println("ID: " + note.getId());
        out.println("Title: " + note.getTitle());
        out.println("Created: " + note.getCreatedAt());
        out.println("Updated: " + note.getUpdatedAt());
        out.println("---");
        out.println(note.getContent());
    }

    private void edit(String id, String title) throws IOException {
        Note existing = store.find(id);
        if (existing == null) {
            out.println("Note not found or ID is ambiguous.");
            return;
        }
        if (title == null || title.trim().isEmpty()) title = existing.getTitle();
        String content = readMultiline("Content (finish with a line containing only .):");
        if (store.edit(existing.getId(), title, content)) {
            out.println("Updated note " + existing.getId().substring(0, 8));
        }
    }

    private void delete(String id) throws IOException {
        Note existing = store.find(id);
        if (existing == null) {
            out.println("Note not found or ID is ambiguous.");
            return;
        }
        if (store.delete(existing.getId())) {
            out.println("Deleted note " + existing.getId().substring(0, 8));
        }
    }

    private void search(String query) {
        if (query == null || query.trim().isEmpty()) throw new IllegalArgumentException("Search text is required.");
        List<Note> matches = store.search(query);
        if (matches.isEmpty()) {
            out.println("No matching notes.");
            return;
        }
        for (Note note : matches) {
            out.printf("%s  %s%n", note.getId().substring(0, 8), note.getTitle());
        }
    }

    private void export(String[] args) throws IOException {
        if (args.length < 2) throw new IllegalArgumentException("Usage: export <id|all> [file]");
        String target = args[1];
        Path destination = args.length > 2
                ? Path.of(join(Arrays.copyOfRange(args, 2, args.length)))
                : target.equalsIgnoreCase("all") ? Path.of("notes-export.txt") : Path.of("note-" + target + ".txt");
        String text;
        if (target.equalsIgnoreCase("all")) {
            text = store.list().stream().map(this::formatExport).collect(Collectors.joining("\n\n"));
        } else {
            Note note = store.find(target);
            if (note == null) throw new IllegalArgumentException("Note not found or ID is ambiguous.");
            text = formatExport(note);
        }
        Files.writeString(destination, text, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        out.println("Exported to " + destination.toAbsolutePath());
    }

    private String formatExport(Note note) {
        return "Title: " + note.getTitle() + "\n"
                + "ID: " + note.getId() + "\n"
                + "Created: " + note.getCreatedAt() + "\n"
                + "Updated: " + note.getUpdatedAt() + "\n\n"
                + note.getContent();
    }

    private String readMultiline(String prompt) {
        out.println(prompt);
        StringBuilder content = new StringBuilder();
        while (input.hasNextLine()) {
            String line = input.nextLine();
            if (line.equals(".")) break;
            if (content.length() > 0) content.append('\n');
            content.append(line);
        }
        return content.toString();
    }

    private String prompt(String prompt) {
        out.print(prompt);
        return input.hasNextLine() ? input.nextLine().trim() : "";
    }

    private String require(String[] args, int index, String command) {
        if (args.length <= index) throw new IllegalArgumentException("Usage: " + command + " <id>");
        return args[index];
    }

    private String join(String[] values) {
        return String.join(" ", values).trim();
    }

    private void help() {
        out.println("""
                Usage:
                  noted add "Title"              Add a note interactively
                  noted list                     List notes
                  noted view <id>                View a note
                  noted edit <id> "New title"    Edit a note
                  noted delete <id>              Delete a note
                  noted search <text>            Search titles and content
                  noted export <id|all> [file]   Export note(s) to a text file
                  noted help                     Show this help

                Run noted with no arguments for interactive mode.
                """);
    }
}
