package abstractfactorypatterns5;

public class SmsSender implements MessageSender {
    @Override
    public void send(String formatted) {
        System.out.println("Sending SMS: " + formatted);
    }
}