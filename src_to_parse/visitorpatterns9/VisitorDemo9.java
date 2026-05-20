package visitorpatterns9;

interface ItemElement {
    int accept(ShoppingCartVisitor visitor);
}

interface ShoppingCartVisitor {
    int visit(MainCourse mainCourse);
    int visit(Dessert dessert);
}

class MainCourse implements ItemElement {
    private final int price;

    public MainCourse(int price) {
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

class Dessert implements ItemElement {
    private final int price;

    public Dessert(int price) {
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

class BillVisitor implements ShoppingCartVisitor {
    @Override
    public int visit(MainCourse mainCourse) {
        System.out.println("Main course price = " + mainCourse.getPrice());
        return mainCourse.getPrice();
    }

    @Override
    public int visit(Dessert dessert) {
        System.out.println("Dessert price = " + dessert.getPrice());
        return dessert.getPrice();
    }
}

public class VisitorDemo9 {

    private static int generateBill(ItemElement[] items, ShoppingCartVisitor visitor) {
        int total = 0;
        for (ItemElement item : items) {
            total += item.accept(visitor);
        }
        return total;
    }

    public static void main(String[] args) {
        ItemElement[] order = new ItemElement[] {
                new MainCourse(250),
                new MainCourse(300),
                new Dessert(150),
                new Dessert(120)
        };

        ShoppingCartVisitor visitor = new BillVisitor();
        int total = generateBill(order, visitor);
        System.out.println("Total bill = " + total);
    }
}
