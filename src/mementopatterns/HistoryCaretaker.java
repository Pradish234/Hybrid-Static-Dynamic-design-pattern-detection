package mementopatterns;

import java.util.Stack;

public class HistoryCaretaker {

    private final Stack<Memento> history = new Stack<>();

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
