package proxypatterns9;

interface Calculator {
    int compute(int x, int y);
}

class RealCalculator implements Calculator {

    @Override
    public int compute(int x, int y) {
        System.out.println("RealCalculator computing...");
        return x + y;
    }
}

class CalculatorProxy implements Calculator {

    private RealCalculator calc = new RealCalculator();

    @Override
    public int compute(int x, int y) {
        System.out.println("Proxy: logging call to compute()");
        return calc.compute(x, y);
    }
}

public class ProxyDemo9 {

    public static void main(String[] args) {
        Calculator c = new CalculatorProxy();
        System.out.println(c.compute(10, 20));
    }
}
