package abstractfactorypatterns8;

public class TextBody implements Body {
    @Override
    public String format(String text) {
        return text;
    }
}
