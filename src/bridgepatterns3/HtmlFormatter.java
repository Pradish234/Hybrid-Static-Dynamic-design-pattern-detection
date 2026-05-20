package bridgepatterns3;

public class HtmlFormatter implements Formatter {
    @Override
    public String format(String title, String body) {
        return "<h1>" + title + "</h1><p>" + body + "</p>";
    }
}