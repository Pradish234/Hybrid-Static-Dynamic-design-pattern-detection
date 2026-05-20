package bridgepatterns9;

public abstract class Document {
    protected Exporter exporter;

    protected Document(Exporter exporter) {
        this.exporter = exporter;
    }

    public abstract void export();
}
