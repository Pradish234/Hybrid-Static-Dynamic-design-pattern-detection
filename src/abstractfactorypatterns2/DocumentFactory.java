package abstractfactorypatterns2;

public interface DocumentFactory {
    TextDocument createTextDocument();
    ImageDocument createImageDocument();
}
