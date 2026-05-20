package mementopatterns5;

class Memento {

    private final String draft;

    public Memento(String draft) {
        this.draft = draft;
    }

    public String getSavedText() {
        return draft;
    }
}

class TextEditor {

    private StringBuilder draft = new StringBuilder();

    public void type(String text) {
        draft.append(text);
        System.out.println("Draft: \"" + draft + "\"");
    }

    public String getContent() {
        return draft.toString();
    }

    public Memento save() {
        System.out.println("Saving blog draft.");
        return new Memento(draft.toString());
    }

    public void restore(Memento memento) {
        if (memento != null) {
            System.out.println("Restoring blog draft.");
            this.draft = new StringBuilder(memento.getSavedText());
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
            System.out.println("No older draft available.");
        }
    }
}

public class MementoDemo5 {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        HistoryCaretaker caretaker = new HistoryCaretaker();

        editor.type("Intro about design patterns. ");
        caretaker.saveState(editor);

        editor.type("Explain Memento with examples. ");
        caretaker.saveState(editor);

        editor.type("Add conclusion and references. ");
        caretaker.saveState(editor);

        System.out.println("Full draft: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After undo: \"" + editor.getContent() + "\"");
    }
}
