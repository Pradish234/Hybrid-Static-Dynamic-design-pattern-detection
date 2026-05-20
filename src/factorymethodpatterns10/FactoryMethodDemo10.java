package factorymethodpatterns10;

interface MessageFormatter {
    String format(String raw);
}

class JsonFormatter implements MessageFormatter {
    @Override
    public String format(String raw) {
        String formatted = "{ \"message\": \"" + raw + "\" }";
        System.out.println("JsonFormatter: " + formatted);
        return formatted;
    }
}

class XmlFormatter implements MessageFormatter {
    @Override
    public String format(String raw) {
        String formatted = "<message>" + raw + "</message>";
        System.out.println("XmlFormatter: " + formatted);
        return formatted;
    }
}

abstract class FormatterCreator {
    public abstract MessageFormatter createFormatter();

    public void sendFormatted(String raw) {
        MessageFormatter f = createFormatter();
        String out = f.format(raw);
        System.out.println("Sending: " + out);
    }
}

class JsonFormatterCreator extends FormatterCreator {
    @Override
    public MessageFormatter createFormatter() {
        MessageFormatter f = new JsonFormatter();
        f.format("Formatter created");
        return f;
    }
}

class XmlFormatterCreator extends FormatterCreator {
    @Override
    public MessageFormatter createFormatter() {
        MessageFormatter f = new XmlFormatter();
        f.format("Formatter created");
        return f;
    }
}

public class FactoryMethodDemo10 {
    public static void main(String[] args) {
        FormatterCreator jsonCreator = new JsonFormatterCreator();
        FormatterCreator xmlCreator = new XmlFormatterCreator();

        jsonCreator.sendFormatted("Hello JSON");
        xmlCreator.sendFormatted("Hello XML");
    }
}
