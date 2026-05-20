package mementopatterns7;

class Memento {

    private final String entry;

    public Memento(String entry) {
        this.entry = entry;
    }

    public String getSavedText() {
        return entry;
    }
}

class TextEditor {

    private StringBuilder entry = new StringBuilder();

    public void type(String text) {
        entry.append(text);
        System.out.println("Diary: \"" + entry + "\"");
    }

    public String getContent() {
        return entry.toString();
    }

    public Memento save() {
        System.out.println("Saving diary entry.");
        return new Memento(entry.toString());
    }

    public void restore(Memento memento) {
        if (memento != null) {
            System.out.println("Restoring diary entry.");
            this.entry = new StringBuilder(memento.getSavedText());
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
            System.out.println("No previous diary version.");
        }
    }
}

public class MementoDemo7 {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        HistoryCaretaker caretaker = new HistoryCaretaker();

        editor.type("Today I worked on my design pattern project. ");
        caretaker.saveState(editor);

        editor.type("We implemented Memento pattern. ");
        caretaker.saveState(editor);

        System.out.println("Diary now: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After undo: \"" + editor.getContent() + "\"");
    }
}
