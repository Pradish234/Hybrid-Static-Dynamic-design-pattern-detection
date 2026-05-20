package abstractfactorypatterns5;

public class SmsNotificationFactory implements NotificationFactory {
    @Override
    public MessageBody createBody() {
        return new SmsBody();
    }

    @Override
    public MessageSender createSender() {
        return new SmsSender();
    }
}