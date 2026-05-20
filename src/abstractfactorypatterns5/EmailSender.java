package abstractfactorypatterns5;

public class EmailSender implements MessageSender {
    @Override
    public void send(String formatted) {
        System.out.println("Sending email: " + formatted);
    }
}