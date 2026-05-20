package abstractfactorypatterns8;

public class TextTitle implements Title {
    @Override
    public String format(String text) {
        return "== " + text.toUpperCase() + " ==";
    }
}