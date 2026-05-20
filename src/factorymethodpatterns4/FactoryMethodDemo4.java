package factorymethodpatterns4;

interface Document {
    void open();
}

class PdfDocument implements Document {
    @Override
    public void open() {
        System.out.println("PdfDocument: opening PDF");
    }
}

class WordDocument implements Document {
    @Override
    public void open() {
        System.out.println("WordDocument: opening Word doc");
    }
}

abstract class DocumentCreator {
    public abstract Document createDocument();

    public void openDocument() {
        Document doc = createDocument();
        doc.open();
    }
}

class PdfCreator extends DocumentCreator {
    @Override
    public Document createDocument() {
        Document d = new PdfDocument();
        d.open();
        return d;
    }
}

class WordCreator extends DocumentCreator {
    @Override
    public Document createDocument() {
        Document d = new WordDocument();
        d.open();
        return d;
    }
}

public class FactoryMethodDemo4 {
    public static void main(String[] args) {
        DocumentCreator c1 = new PdfCreator();
        DocumentCreator c2 = new WordCreator();

        c1.openDocument();
        c2.openDocument();
    }
}
