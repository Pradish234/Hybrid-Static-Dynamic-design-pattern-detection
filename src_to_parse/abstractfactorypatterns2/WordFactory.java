package abstractfactorypatterns2;

public class WordFactory implements DocumentFactory {
    @Override
    public TextDocument createTextDocument() {
        return new WordTextDocument();
    }

    @Override
    public ImageDocument createImageDocument() {
        return new WordImageDocument();
    }
}