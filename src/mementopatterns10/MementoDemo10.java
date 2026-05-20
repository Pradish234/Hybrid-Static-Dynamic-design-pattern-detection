package mementopatterns10;

class Memento {

    private final String text;

    public Memento(String text) {
        this.text = text;
    }

    public String getSavedText() {
        return text;
    }
}

class TextEditor {

    private StringBuilder scratch = new StringBuilder();

    public void type(String text) {
        scratch.append(text);
        System.out.println("Scratchpad: \"" + scratch + "\"");
    }

    public String getContent() {
        return scratch.toString();
    }

    public Memento save() {
        System.out.println("Saving scratchpad.");
        return new Memento(scratch.toString());
    }

    public void restore(Memento memento) {
        if (memento != null) {
            System.out.println("Restoring scratchpad.");
            this.scratch = new StringBuilder(memento.getSavedText());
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
            System.out.println("No previous scratch version.");
        }
    }
}

public class MementoDemo10 {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        HistoryCaretaker caretaker = new HistoryCaretaker();

        editor.type("Idea 1: use ML for patterns. ");
        caretaker.saveState(editor);

        editor.type("Idea 2: add dynamic traces. ");
        caretaker.saveState(editor);

        System.out.println("Scratchpad: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After undo: \"" + editor.getContent() + "\"");
    }
}
