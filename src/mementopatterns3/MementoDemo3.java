package mementopatterns3;

class Memento {

    private final String code;

    public Memento(String code) {
        this.code = code;
    }

    public String getSavedText() {
        return code;
    }
}

class TextEditor {

    private StringBuilder code = new StringBuilder();

    public void type(String line) {
        code.append(line).append("\n");
        System.out.println("Current code:\n" + code);
    }

    public String getContent() {
        return code.toString();
    }

    public Memento save() {
        System.out.println("Saving code snapshot.");
        return new Memento(code.toString());
    }

    public void restore(Memento memento) {
        if (memento != null) {
            System.out.println("Restoring code snapshot.");
            this.code = new StringBuilder(memento.getSavedText());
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
            System.out.println("No snapshots left.");
        }
    }
}

public class MementoDemo3 {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        HistoryCaretaker caretaker = new HistoryCaretaker();

        editor.type("int x = 10;");
        caretaker.saveState(editor);

        editor.type("x = x + 5;");
        caretaker.saveState(editor);

        editor.type("System.out.println(x);");
        caretaker.saveState(editor);

        System.out.println("Final code:\n" + editor.getContent());

        caretaker.undo(editor);
        System.out.println("After undo:\n" + editor.getContent());
    }
}
