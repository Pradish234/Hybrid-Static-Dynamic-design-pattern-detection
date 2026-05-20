package statepatterns8;

interface PrinterState {
    void print(PrinterContext ctx);
    void refillPaper(PrinterContext ctx);
}

class ReadyState implements PrinterState {
    @Override
    public void print(PrinterContext ctx) {
        System.out.println("Ready -> Printing");
        ctx.setState(new PrintingState());
        ctx.print();
    }

    @Override
    public void refillPaper(PrinterContext ctx) {
        System.out.println("Paper already available.");
    }
}

class PrintingState implements PrinterState {
    @Override
    public void print(PrinterContext ctx) {
        System.out.println("Printing one page...");
        System.out.println("Printer -> OutOfPaper");
        ctx.setState(new OutOfPaperState());
    }

    @Override
    public void refillPaper(PrinterContext ctx) {
        System.out.println("Cannot refill while printing.");
    }
}

class OutOfPaperState implements PrinterState {
    @Override
    public void print(PrinterContext ctx) {
        System.out.println("Cannot print. Out of paper.");
    }

    @Override
    public void refillPaper(PrinterContext ctx) {
        System.out.println("OutOfPaper -> Ready");
        ctx.setState(new ReadyState());
    }
}

class PrinterContext {

    private PrinterState state;

    public PrinterContext() {
        state = new ReadyState();
        System.out.println("Initial state: Ready");
    }

    public void setState(PrinterState state) {
        this.state = state;
    }

    public void print() {
        state.print(this);
    }

    public void refillPaper() {
        state.refillPaper(this);
    }
}

public class StateDemo8 {
    public static void main(String[] args) {
        PrinterContext printer = new PrinterContext();
        printer.print();
        printer.print();
        printer.refillPaper();
        printer.print();
    }
}
