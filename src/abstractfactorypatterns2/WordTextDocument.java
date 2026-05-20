package abstractfactorypatterns2;

public class WordTextDocument implements TextDocument {
    @Override
    public void write(String text) {
        System.out.println("Writing Word text: " + text);
    }
}