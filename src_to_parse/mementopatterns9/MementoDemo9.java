package mementopatterns9;

class Memento {

    private final String snippet;

    public Memento(String snippet) {
        this.snippet = snippet;
    }

    public String getSavedText() {
        return snippet;
    }
}

class TextEditor {

    private StringBuilder snippet = new StringBuilder();

    public void type(String text) {
        snippet.append(text);
        System.out.println("Snippet: \"" + snippet + "\"");
    }

    public String getContent() {
        return snippet.toString();
    }

    public Memento save() {
        System.out.println("Saving snippet.");
        return new Memento(snippet.toString());
    }

    public void restore(Memento memento) {
        if (memento != null) {
            System.out.println("Restoring snippet.");
            this.snippet = new StringBuilder(memento.getSavedText());
        }
    }
}

class HistoryCaretaker {

    private final java.util.Stack<Memento> history = new java.util.Stack<>();

    public void saveState(TextEditor editor) {
        if (editor != null) {
            history.push(editor.save());
        }
    }

    public void undo(TextEditor editor) {
        if (editor == null) return;
        if (!history.isEmpty()) {
            editor.restore(history.pop());
        } else {
            System.out.println("No previous snippet.");
        }
    }
}

public class MementoDemo9 {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        HistoryCaretaker caretaker = new HistoryCaretaker();

        editor.type("System.out.println(\"Hello\"); ");
        caretaker.saveState(editor);

        editor.type("// debug line ");
        caretaker.saveState(editor);

        System.out.println("Snippet now: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After undo: \"" + editor.getContent() + "\"");
    }
}
