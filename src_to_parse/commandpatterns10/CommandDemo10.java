package commandpatterns10;

interface Command {
    void execute();
}

class Printer {
    public void printDocument(String name) {
        System.out.println("Printing: " + name);
    }
}

class PrintCommand implements Command {
    private final Printer printer;
    private final String documentName;

    PrintCommand(Printer printer, String documentName) {
        this.printer = printer;
        this.documentName = documentName;
    }

    public void execute() {
        printer.printDocument(documentName);
    }
}

class PrintInvoker {
    public void submit(Command command) {
        command.execute();
    }
}

public class CommandDemo10 {
    public static void main(String[] args) {
        Printer printer = new Printer();
        PrintInvoker invoker = new PrintInvoker();

        invoker.submit(new PrintCommand(printer, "report.pdf"));
        invoker.submit(new PrintCommand(printer, "invoice.docx"));
    }
}
