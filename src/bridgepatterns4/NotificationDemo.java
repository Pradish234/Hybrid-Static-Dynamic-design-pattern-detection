package bridgepatterns4;

public class NotificationDemo {
    public static void main(String[] args) {
        Notification emailAlert = new AlertNotification(new EmailSender());
        emailAlert.notifyUser("High CPU usage");

        Notification smsAlert = new AlertNotification(new SmsSender());
        smsAlert.notifyUser("Disk almost full");
    }
}