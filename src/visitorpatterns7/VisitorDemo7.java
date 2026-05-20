package visitorpatterns7;

interface ItemElement {
    int accept(ShoppingCartVisitor visitor);
}

interface ShoppingCartVisitor {
    int visit(VideoCourse videoCourse);
    int visit(Ebook ebook);
}

class VideoCourse implements ItemElement {
    private final int price;
    private final int durationHours;

    public VideoCourse(int price, int durationHours) {
        this.price = price;
        this.durationHours = durationHours;
    }

    public int getPrice() {
        return price;
    }

    public int getDurationHours() {
        return durationHours;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class Ebook implements ItemElement {
    private final int price;
    private final int pages;

    public Ebook(int price, int pages) {
        this.price = price;
        this.pages = pages;
    }

    public int getPrice() {
        return price;
    }

    public int getPages() {
        return pages;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class LearningValueVisitor implements ShoppingCartVisitor {
    @Override
    public int visit(VideoCourse videoCourse) {
        int value = videoCourse.getPrice() / videoCourse.getDurationHours();
        System.out.println("Video course cost per hour = " + value);
        return value;
    }

    @Override
    public int visit(Ebook ebook) {
        int value = ebook.getPrice() / ebook.getPages();
        System.out.println("Ebook cost per page = " + value);
        return value;
    }
}

public class VisitorDemo7 {

    private static int overallValue(ItemElement[] items, ShoppingCartVisitor visitor) {
        int total = 0;
        for (ItemElement item : items) {
            total += item.accept(visitor);
        }
        return total;
    }

    public static void main(String[] args) {
        ItemElement[] items = new ItemElement[] {
                new VideoCourse(2000, 20),
                new Ebook(500, 100),
                new VideoCourse(1500, 15)
        };

        ShoppingCartVisitor visitor = new LearningValueVisitor();
        int total = overallValue(items, visitor);
        System.out.println("Total value metric = " + total);
    }
}
