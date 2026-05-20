package bridgepatterns3;

public abstract class Report {
    protected Formatter formatter;

    protected Report(Formatter formatter) {
        this.formatter = formatter;
    }

    public abstract void print(String body);
}