package abstractfactorypatterns2;

public class PdfTextDocument implements TextDocument {
    @Override
    public void write(String text) {
        System.out.println("Writing PDF text: " + text);
    }
}