package abstractfactorypatterns2;

public class PdfImageDocument implements ImageDocument {
    @Override
    public void insertImage(String name) {
        System.out.println("Inserting image into PDF: " + name);
    }
}