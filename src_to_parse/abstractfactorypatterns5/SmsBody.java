package abstractfactorypatterns5;

public class SmsBody implements MessageBody {
    @Override
    public String format(String text) {
        return "SMS: " + text;
    }
}