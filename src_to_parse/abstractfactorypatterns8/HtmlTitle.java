package abstractfactorypatterns8;

public class HtmlTitle implements Title {
    @Override
    public String format(String text) {
        return "<h1>" + text + "</h1>";
    }
}