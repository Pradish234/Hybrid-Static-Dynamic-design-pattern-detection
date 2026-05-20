package proxypatterns6;

interface Printer {
    void print();
}

class RealPrinter implements Printer {

    public RealPrinter() {
        System.out.println("Starting RealPrinter...");
    }

    @Override
    public void print() {
        System.out.println("RealPrinter: Printing document");
    }
}

class PrinterProxy implements Printer {

    private RealPrinter printer;

    @Override
    public void print() {
        if (printer == null) {
            printer = new RealPrinter();
        }
        printer.print();
    }
}

public class ProxyDemo6 {

    public static void main(String[] args) {
        Printer p = new PrinterProxy();
        p.print();
        p.print();
    }
}
