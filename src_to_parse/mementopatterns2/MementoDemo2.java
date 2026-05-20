package mementopatterns2;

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
        System.out.println("Saving paragraph: \"" + content + "\"");
        return new Memento(content.toString());
    }

    public void restore(Memento memento) {
        if (memento != null) {
            System.out.println("Reverting to: \"" + memento.getSavedText() + "\"");
            this.content = new StringBuilder(memento.getSavedText());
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
        if (editor == null) {
            return;
        }
        if (!history.isEmpty()) {
            editor.restore(history.pop());
        } else {
            System.out.println("Nothing to undo.");
        }
    }
}

public class MementoDemo2 {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        HistoryCaretaker caretaker = new HistoryCaretaker();

        editor.type("First sentence. ");
        caretaker.saveState(editor);

        editor.type("Second sentence. ");
        caretaker.saveState(editor);

        editor.type("Third sentence. ");
        caretaker.saveState(editor);

        System.out.println("Full text: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After undo 1: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After undo 2: \"" + editor.getContent() + "\"");
    }
}
