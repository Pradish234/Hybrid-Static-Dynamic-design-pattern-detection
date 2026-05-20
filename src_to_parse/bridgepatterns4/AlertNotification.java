package bridgepatterns4;

public class AlertNotification extends Notification {

    public AlertNotification(MessageSender sender) {
        super(sender);
    }

    @Override
    public void notifyUser(String body) {
        sender.sendMessage("ALERT", body);
    }
}