package abstractfactorypatterns5;

public interface NotificationFactory {
    MessageBody createBody();
    MessageSender createSender();
}