package proxypatterns4;

interface ExpensiveObject {
    void process();
}

class RealExpensiveObject implements ExpensiveObject {

    public RealExpensiveObject() {
        System.out.println("Creating very costly object...");
    }

    @Override
    public void process() {
        System.out.println("RealExpensiveObject is processing...");
    }
}

class ExpensiveObjectProxy implements ExpensiveObject {

    private RealExpensiveObject realObject;

    @Override
    public void process() {
        if (realObject == null) {
            realObject = new RealExpensiveObject();
        }
        realObject.process();
    }
}

public class ProxyDemo4 {

    public static void main(String[] args) {
        ExpensiveObject obj = new ExpensiveObjectProxy();
        obj.process();
        obj.process();
    }
}
