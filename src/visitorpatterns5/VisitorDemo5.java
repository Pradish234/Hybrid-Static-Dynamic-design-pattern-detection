package visitorpatterns5;

interface ItemElement {
    int accept(ShoppingCartVisitor visitor);
}

interface ShoppingCartVisitor {
    int visit(CarPolicy carPolicy);
    int visit(HealthPolicy healthPolicy);
}

class CarPolicy implements ItemElement {
    private final int premium;

    public CarPolicy(int premium) {
        this.premium = premium;
    }

    public int getPremium() {
        return premium;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class HealthPolicy implements ItemElement {
    private final int premium;

    public HealthPolicy(int premium) {
        this.premium = premium;
    }

    public int getPremium() {
        return premium;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class RiskAssessmentVisitor implements ShoppingCartVisitor {
    @Override
    public int visit(CarPolicy carPolicy) {
        int riskScore = carPolicy.getPremium() / 100;
        System.out.println("Car policy risk score = " + riskScore);
        return riskScore;
    }

    @Override
    public int visit(HealthPolicy healthPolicy) {
        int riskScore = healthPolicy.getPremium() / 80;
        System.out.println("Health policy risk score = " + riskScore);
        return riskScore;
    }
}

public class VisitorDemo5 {

    private static int totalRisk(ItemElement[] elements, ShoppingCartVisitor visitor) {
        int total = 0;
        for (ItemElement e : elements) {
            total += e.accept(visitor);
        }
        return total;
    }

    public static void main(String[] args) {
        ItemElement[] policies = new ItemElement[] {
                new CarPolicy(10000),
                new HealthPolicy(15000),
                new CarPolicy(8000)
        };

        ShoppingCartVisitor visitor = new RiskAssessmentVisitor();
        int risk = totalRisk(policies, visitor);
        System.out.println("Total risk score = " + risk);
    }
}
