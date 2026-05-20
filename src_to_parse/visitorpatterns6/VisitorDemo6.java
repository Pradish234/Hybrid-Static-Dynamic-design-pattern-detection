package visitorpatterns6;

interface ItemElement {
    int accept(ShoppingCartVisitor visitor);
}

interface ShoppingCartVisitor {
    int visit(Cpu cpu);
    int visit(Keyboard keyboard);
}

class Cpu implements ItemElement {
    private final int price;

    public Cpu(int price) {
        this.price = price;
    }

    public int getPrice() {
        return price;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class Keyboard implements ItemElement {
    private final int price;

    public Keyboard(int price) {
        this.price = price;
    }

    public int getPrice() {
        return price;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class DiagnosticsVisitor implements ShoppingCartVisitor {
    @Override
    public int visit(Cpu cpu) {
        System.out.println("Checking CPU, price = " + cpu.getPrice());
        return cpu.getPrice();
    }

    @Override
    public int visit(Keyboard keyboard) {
        System.out.println("Checking keyboard, price = " + keyboard.getPrice());
        return keyboard.getPrice();
    }
}

public class VisitorDemo6 {

    private static int diagnostics(ItemElement[] elements, ShoppingCartVisitor visitor) {
        int sum = 0;
        for (ItemElement e : elements) {
            sum += e.accept(visitor);
        }
        return sum;
    }

    public static void main(String[] args) {
        ItemElement[] parts = new ItemElement[] {
                new Cpu(10000),
                new Keyboard(1500),
                new Keyboard(1200)
        };

        ShoppingCartVisitor visitor = new DiagnosticsVisitor();
        int total = diagnostics(parts, visitor);
        System.out.println("Diagnostics sum = " + total);
    }
}
