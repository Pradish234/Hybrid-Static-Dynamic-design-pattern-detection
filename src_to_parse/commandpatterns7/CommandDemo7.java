package commandpatterns7;

interface Command {
    void execute();
}

class FileSystemReceiver {
    public void openFile() {
        System.out.println("File opened");
    }

    public void writeFile() {
        System.out.println("File written");
    }

    public void closeFile() {
        System.out.println("File closed");
    }
}

class OpenFileCommand implements Command {
    private final FileSystemReceiver receiver;

    OpenFileCommand(FileSystemReceiver receiver) {
        this.receiver = receiver;
    }

    public void execute() {
        receiver.openFile();
    }
}

class WriteFileCommand implements Command {
    private final FileSystemReceiver receiver;

    WriteFileCommand(FileSystemReceiver receiver) {
        this.receiver = receiver;
    }

    public void execute() {
        receiver.writeFile();
    }
}

class CloseFileCommand implements Command {
    private final FileSystemReceiver receiver;

    CloseFileCommand(FileSystemReceiver receiver) {
        this.receiver = receiver;
    }

    public void execute() {
        receiver.closeFile();
    }
}

class FileInvoker {
    private final Command command;

    FileInvoker(Command command) {
        this.command = command;
    }

    public void execute() {
        command.execute();
    }
}

public class CommandDemo7 {
    public static void main(String[] args) {
        FileSystemReceiver receiver = new FileSystemReceiver();

        new FileInvoker(new OpenFileCommand(receiver)).execute();
        new FileInvoker(new WriteFileCommand(receiver)).execute();
        new FileInvoker(new CloseFileCommand(receiver)).execute();
    }
}
