package bridgepatterns9;

public class ExportDemo {
    public static void main(String[] args) {
        Document pdfInvoice = new InvoiceDocument(new PdfExporter());
        pdfInvoice.export();

        Document wordInvoice = new InvoiceDocument(new WordExporter());
        wordInvoice.export();
    }
}