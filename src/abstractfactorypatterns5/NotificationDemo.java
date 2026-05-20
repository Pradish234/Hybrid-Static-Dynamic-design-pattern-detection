package abstractfactorypatterns5;

public class NotificationDemo {
    public static void main(String[] args) {
        NotificationFactory factory = new EmailNotificationFactory(); // or SmsNotificationFactory
        MessageBody body = factory.createBody();
        MessageSender sender = factory.createSender();

        String formatted = body.format("Your OTP is 1234");
        sender.send(formatted);
    }
}