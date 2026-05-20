package mementopatterns8;

class Memento {

    private final String log;

    public Memento(String log) {
        this.log = log;
    }

    public String getSavedText() {
        return log;
    }
}

class TextEditor {

    private StringBuilder log = new StringBuilder();

    public void type(String cmd) {
        log.append(cmd).append("\n");
        System.out.println("Log:\n" + log);
    }

    public String getContent() {
        return log.toString();
    }

    public Memento save() {
        System.out.println("Saving log snapshot.");
        return new Memento(log.toString());
    }

    public void restore(Memento memento) {
        if (memento != null) {
            System.out.println("Restoring log snapshot.");
            this.log = new StringBuilder(memento.getSavedText());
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
            System.out.println("No previous log snapshot.");
        }
    }
}

public class MementoDemo8 {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        HistoryCaretaker caretaker = new HistoryCaretaker();

        editor.type("RUN build");
        caretaker.saveState(editor);

        editor.type("RUN tests");
        caretaker.saveState(editor);

        editor.type("DEPLOY to staging");
        caretaker.saveState(editor);

        System.out.println("Final log:\n" + editor.getContent());

        caretaker.undo(editor);
        System.out.println("After undo:\n" + editor.getContent());
    }
}
