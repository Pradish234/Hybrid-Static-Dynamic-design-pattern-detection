package abstractfactorypatterns2;

public class PdfFactory implements DocumentFactory {
    @Override
    public TextDocument createTextDocument() {
        return new PdfTextDocument();
    }

    @Override
    public ImageDocument createImageDocument() {
        return new PdfImageDocument();
    }
}