package adapterpatterns5;

public class NotificationDemo {
    public static void main(String[] args) {
        Notifier email = new EmailNotifier();
        email.send("Server started");

        Notifier slack = new SlackAdapter(new LegacySlackClient(), "alerts");
        slack.send("High CPU usage");
    }
}