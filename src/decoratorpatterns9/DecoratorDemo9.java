package decoratorpatterns9;

interface PriceCalculator {
    double calculate(double base);
}

class BasePriceCalculator implements PriceCalculator {
    public double calculate(double base) {
        return base;
    }
}

abstract class PriceDecorator implements PriceCalculator {
    protected final PriceCalculator inner;

    protected PriceDecorator(PriceCalculator inner) {
        this.inner = inner;
    }

    public double calculate(double base) {
        return inner.calculate(base);
    }
}

class SeasonalDiscountDecorator extends PriceDecorator {
    public SeasonalDiscountDecorator(PriceCalculator inner) {
        super(inner);
    }

    public double calculate(double base) {
        return super.calculate(base) * 0.9;
    }
}

class CouponDiscountDecorator extends PriceDecorator {
    public CouponDiscountDecorator(PriceCalculator inner) {
        super(inner);
    }

    public double calculate(double base) {
        return super.calculate(base) - 20.0;
    }
}

public class DecoratorDemo9 {
    public static void main(String[] args) {
        PriceCalculator calc = new BasePriceCalculator();
        calc = new SeasonalDiscountDecorator(calc);
        calc = new CouponDiscountDecorator(calc);

        double finalPrice = calc.calculate(200.0);
        System.out.println("Final price: " + finalPrice);
    }
}
