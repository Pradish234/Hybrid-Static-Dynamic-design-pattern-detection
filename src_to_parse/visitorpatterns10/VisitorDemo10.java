package visitorpatterns10;

interface ItemElement {
    int accept(ShoppingCartVisitor visitor);
}

interface ShoppingCartVisitor {
    int visit(LibraryBook book);
    int visit(Magazine magazine);
}

class LibraryBook implements ItemElement {
    private final int pages;

    public LibraryBook(int pages) {
        this.pages = pages;
    }

    public int getPages() {
        return pages;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class Magazine implements ItemElement {
    private final int pages;

    public Magazine(int pages) {
        this.pages = pages;
    }

    public int getPages() {
        return pages;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class ReadingTimeVisitor implements ShoppingCartVisitor {
    @Override
    public int visit(LibraryBook book) {
        int time = book.getPages() / 2; // minutes
        System.out.println("Book reading time = " + time + " minutes");
        return time;
    }

    @Override
    public int visit(Magazine magazine) {
        int time = magazine.getPages() / 3;
        System.out.println("Magazine reading time = " + time + " minutes");
        return time;
    }
}

class PageCountVisitor implements ShoppingCartVisitor {
    @Override
    public int visit(LibraryBook book) {
        System.out.println("Book pages = " + book.getPages());
        return book.getPages();
    }

    @Override
    public int visit(Magazine magazine) {
        System.out.println("Magazine pages = " + magazine.getPages());
        return magazine.getPages();
    }
}

public class VisitorDemo10 {

    private static int aggregate(ItemElement[] elements, ShoppingCartVisitor visitor) {
        int total = 0;
        for (ItemElement e : elements) {
            total += e.accept(visitor);
        }
        return total;
    }

    public static void main(String[] args) {
        ItemElement[] items = new ItemElement[] {
                new LibraryBook(300),
                new Magazine(60),
                new LibraryBook(150)
        };

        ShoppingCartVisitor timeVisitor = new ReadingTimeVisitor();
        int totalTime = aggregate(items, timeVisitor);
        System.out.println("Total reading time = " + totalTime);

        ShoppingCartVisitor pagesVisitor = new PageCountVisitor();
        int totalPages = aggregate(items, pagesVisitor);
        System.out.println("Total pages = " + totalPages);
    }
}
