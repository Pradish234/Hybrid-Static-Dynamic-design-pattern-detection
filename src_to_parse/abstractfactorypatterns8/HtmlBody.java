package abstractfactorypatterns8;

public class HtmlBody implements Body {
    @Override
    public String format(String text) {
        return "<p>" + text + "</p>";
    }
}