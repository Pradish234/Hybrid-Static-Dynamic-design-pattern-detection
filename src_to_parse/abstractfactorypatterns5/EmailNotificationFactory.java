package abstractfactorypatterns5;

public class EmailNotificationFactory implements NotificationFactory {
    @Override
    public MessageBody createBody() {
        return new EmailBody();
    }

    @Override
    public MessageSender createSender() {
        return new EmailSender();
    }
}
