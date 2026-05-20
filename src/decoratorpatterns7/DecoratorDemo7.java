package decoratorpatterns7;

interface Text {
    String render();
}

class PlainText implements Text {
    private final String value;

    PlainText(String value) {
        this.value = value;
    }

    public String render() {
        return value;
    }
}

abstract class TextDecorator implements Text {
    protected final Text text;

    protected TextDecorator(Text text) {
        this.text = text;
    }

    public String render() {
        return text.render();
    }
}

class BoldDecorator extends TextDecorator {
    public BoldDecorator(Text text) {
        super(text);
    }

    public String render() {
        return "<b>" + super.render() + "</b>";
    }
}

class UnderlineDecorator extends TextDecorator {
    public UnderlineDecorator(Text text) {
        super(text);
    }

    public String render() {
        return "<u>" + super.render() + "</u>";
    }
}

public class DecoratorDemo7 {
    public static void main(String[] args) {
        Text t = new PlainText("Hello Decorator");
        t = new BoldDecorator(new UnderlineDecorator(t));
        System.out.println(t.render());
    }
}
