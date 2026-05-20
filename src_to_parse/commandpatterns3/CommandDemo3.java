package commandpatterns3;

interface Command {
    void execute();
}

class TextEditor {
    private String text = "";

    public void write(String newText) {
        text += newText;
        System.out.println("Editor text: " + text);
    }

    public void clear() {
        text = "";
        System.out.println("Editor cleared");
    }
}

class WriteCommand implements Command {
    private final TextEditor editor;
    private final String text;

    WriteCommand(TextEditor editor, String text) {
        this.editor = editor;
        this.text = text;
    }

    public void execute() {
        editor.write(text);
    }
}

class ClearCommand implements Command {
    private final TextEditor editor;

    ClearCommand(TextEditor editor) {
        this.editor = editor;
    }

    public void execute() {
        editor.clear();
    }
}

class EditorInvoker {
    private Command command;

    public void setCommand(Command command) {
        this.command = command;
    }

    public void click() {
        if (command != null) {
            command.execute();
        }
    }
}

public class CommandDemo3 {
    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        EditorInvoker invoker = new EditorInvoker();

        invoker.setCommand(new WriteCommand(editor, "Hello "));
        invoker.click();

        invoker.setCommand(new WriteCommand(editor, "World"));
        invoker.click();

        invoker.setCommand(new ClearCommand(editor));
        invoker.click();
    }
}
