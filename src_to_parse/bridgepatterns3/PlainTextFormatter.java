package bridgepatterns3;

public class PlainTextFormatter implements Formatter {
    @Override
    public String format(String title, String body) {
        return title + ": " + body;
    }
}