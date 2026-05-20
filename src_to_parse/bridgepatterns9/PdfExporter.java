package bridgepatterns9;

public class PdfExporter implements Exporter {
    @Override
    public void export(String title, String content) {
        System.out.println("PDF: " + title + " -> " + content);
    }
}