package builderpatterns10;

class Notification {
    private String header;
    private String message;

    public void setHeader(String header) {
        this.header = header;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void send() {
        System.out.println("[" + header + "] " + message);
    }
}

interface NotificationBuilder {
    void buildHeader();
    void buildMessage();
    Notification getResult();
}

class ErrorNotificationBuilder implements NotificationBuilder {
    private Notification notification = new Notification();

    public void buildHeader() {
        notification.setHeader("ERROR");
    }

    public void buildMessage() {
        notification.setMessage("Something went wrong.");
    }

    public Notification getResult() {
        return notification;
    }
}

class NotificationDirector {
    private final NotificationBuilder builder;

    public NotificationDirector(NotificationBuilder builder) {
        this.builder = builder;
    }

    public void createNotification() {
        builder.buildHeader();
        builder.buildMessage();
    }
}

public class BuilderDemo10 {
    public static void main(String[] args) {
        NotificationBuilder builder = new ErrorNotificationBuilder();
        NotificationDirector director = new NotificationDirector(builder);

        director.createNotification();
        Notification n = builder.getResult();
        n.send();
    }
}
