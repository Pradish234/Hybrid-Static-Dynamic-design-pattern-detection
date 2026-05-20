package bridgepatterns4;

public class EmailSender implements MessageSender {
    @Override
    public void sendMessage(String subject, String body) {
        System.out.println("EMAIL: " + subject + " - " + body);
    }
}