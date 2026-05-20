package mementopatterns;

public class MementoDemo {

    public static void main(String[] args) {

        TextEditor editor = new TextEditor();
        HistoryCaretaker caretaker = new HistoryCaretaker();

        System.out.println("=== Typing and saving states ===");
        editor.type("Hello");
        caretaker.saveState(editor);

        editor.type(", world");
        caretaker.saveState(editor);

        editor.type("! This is a test.");
        caretaker.saveState(editor);

        System.out.println("\nFinal content: \"" + editor.getContent() + "\"");

        System.out.println("\n=== Undo operations ===");
        caretaker.undo(editor);
        System.out.println("After 1st undo: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After 2nd undo: \"" + editor.getContent() + "\"");

        caretaker.undo(editor);
        System.out.println("After 3rd undo: \"" + editor.getContent() + "\"");
    }
}
