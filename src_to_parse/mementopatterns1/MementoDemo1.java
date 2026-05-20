package mementopatterns1;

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

    private StringBuilder content = new StringBuilder();

    public void type(String newText) {
        content.append(newText);
        System.out.println("Current content: \"" + content + "\"");
    }

    public String getContent() {
        return content.toString();
    }

    public Memento save() {
        System.out.println("Saving state: \"" + content + "\"");
        return new Memento(content.toString());
    }

    public void restore(Memento memento) {
        if (memento != null) {
            System.out.println("Restoring to: \"" + memento.getSavedText() + "\"");
            this.content = new StringBuilder(memento.getSavedText());
        }
    }
}

class HistoryCaretaker {

    private final java.util.Stack<Memento> history = new java.util.Stack<>();

    public void saveState(TextEditor editor) {
        if (editor != null) {
            Memento m = editor.save();
            history.push(m);
        }
    }

    public void undo(TextEditor editor) {
        if (editor == null) {
            return;
        }
        if (!history.isEmpty()) {
            Memento last = history.pop();
            editor.restore(last);
        } else {
            System.out.println("No previous states to restore.");
        }
    }
}

public class MementoDemo1 {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        HistoryCaretaker caretaker = new HistoryCaretaker();

        editor.type("Hello");
        caretaker.saveState(editor);

        editor.type(", world");
        caretaker.saveState(editor);

        editor.type("! This is demo 1.");
        caretaker.saveState(editor);

        System.out.println("Final: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After undo 1: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After undo 2: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After undo 3: \"" + editor.getContent() + "\"");
    }
}
