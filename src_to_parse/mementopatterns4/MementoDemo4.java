package mementopatterns4;

class Memento {

    private final String notes;

    public Memento(String notes) {
        this.notes = notes;
    }

    public String getSavedText() {
        return notes;
    }
}

class TextEditor {

    private StringBuilder notes = new StringBuilder();

    public void type(String newText) {
        notes.append(newText);
        System.out.println("Notes: \"" + notes + "\"");
    }

    public String getContent() {
        return notes.toString();
    }

    public Memento save() {
        System.out.println("Saving notes snapshot.");
        return new Memento(notes.toString());
    }

    public void restore(Memento memento) {
        if (memento != null) {
            System.out.println("Restoring notes snapshot.");
            this.notes = new StringBuilder(memento.getSavedText());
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
            System.out.println("No previous notes to restore.");
        }
    }
}

public class MementoDemo4 {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        HistoryCaretaker caretaker = new HistoryCaretaker();

        editor.type("TODO: Study design patterns. ");
        caretaker.saveState(editor);

        editor.type("TODO: Implement Memento pattern. ");
        caretaker.saveState(editor);

        System.out.println("Current notes: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After undo: \"" + editor.getContent() + "\"");
    }
}
