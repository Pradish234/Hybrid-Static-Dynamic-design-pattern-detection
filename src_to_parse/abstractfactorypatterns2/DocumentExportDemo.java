package abstractfactorypatterns2;

public class DocumentExportDemo {

    private static void export(DocumentFactory factory) {
        TextDocument textDoc = factory.createTextDocument();
        ImageDocument imageDoc = factory.createImageDocument();

        textDoc.write("Hello, patterns!");
        imageDoc.insertImage("diagram.png");
    }

    public static void main(String[] args) {
        DocumentFactory factory = new PdfFactory(); // or new WordFactory()
        export(factory);
    }
}