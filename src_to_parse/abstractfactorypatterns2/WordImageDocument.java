package abstractfactorypatterns2;

public class WordImageDocument implements ImageDocument {
    @Override
    public void insertImage(String name) {
        System.out.println("Inserting image into Word: " + name);
    }
}