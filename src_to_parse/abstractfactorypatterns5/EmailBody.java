package abstractfactorypatterns5;

public class EmailBody implements MessageBody {
    @Override
    public String format(String text) {
        return "EMAIL: " + text;
    }
}