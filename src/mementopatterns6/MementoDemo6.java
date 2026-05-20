package mementopatterns6;

class Memento {

    private final String mail;

    public Memento(String mail) {
        this.mail = mail;
    }

    public String getSavedText() {
        return mail;
    }
}

class TextEditor {

    private StringBuilder mail = new StringBuilder();

    public void type(String text) {
        mail.append(text);
        System.out.println("Mail: \"" + mail + "\"");
    }

    public String getContent() {
        return mail.toString();
    }

    public Memento save() {
        System.out.println("Saving mail draft.");
        return new Memento(mail.toString());
    }

    public void restore(Memento memento) {
        if (memento != null) {
            System.out.println("Restoring mail draft.");
            this.mail = new StringBuilder(memento.getSavedText());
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
            System.out.println("No previous version of mail.");
        }
    }
}

public class MementoDemo6 {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        HistoryCaretaker caretaker = new HistoryCaretaker();

        editor.type("Dear Professor, ");
        caretaker.saveState(editor);

        editor.type("I have attached my project report. ");
        caretaker.saveState(editor);

        editor.type("Kindly review it. ");
        caretaker.saveState(editor);

        System.out.println("Mail draft: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After undo: \"" + editor.getContent() + "\"");
    }
}
