package bridgepatterns9;

public class InvoiceDocument extends Document {

    public InvoiceDocument(Exporter exporter) {
        super(exporter);
    }

    @Override
    public void export() {
        exporter.export("Invoice #123", "Amount: 1000");
    }
}