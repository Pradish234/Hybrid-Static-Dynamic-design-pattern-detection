package bridgepatterns4;

public class SmsSender implements MessageSender {
    @Override
    public void sendMessage(String subject, String body) {
        System.out.println("SMS: " + subject + " - " + body);
    }
}
