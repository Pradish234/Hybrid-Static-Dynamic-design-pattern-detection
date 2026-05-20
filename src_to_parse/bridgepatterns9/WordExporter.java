package bridgepatterns9;

public class WordExporter implements Exporter {
    @Override
    public void export(String title, String content) {
        System.out.println("WORD: " + title + " -> " + content);
    }
}