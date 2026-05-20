package mediatorpatterns6;

interface ChatMediator {
    void registerUser(User user);
    void sendMessage(String msg, User from);
}

class NotificationMediator implements ChatMediator {

    private java.util.List<User> subscribers = new java.util.ArrayList<>();

    @Override
    public void registerUser(User user) {
        if (user != null && !subscribers.contains(user)) {
            subscribers.add(user);
        }
    }

    @Override
    public void sendMessage(String msg, User from) {
        for (User u : subscribers) {
            if (u != from) {
                u.receive(msg);
            }
        }
    }
}

abstract class User {
    protected ChatMediator mediator;
    protected String name;

    public User(ChatMediator mediator, String name) {
        this.mediator = mediator;
        this.name = name;
    }

    public abstract void send(String msg);
    public abstract void receive(String msg);
}

class MobileUser extends User {

    public MobileUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[Mobile " + name + "] sends: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[Mobile " + name + "] notification: " + msg);
    }
}

class WebUser extends User {

    public WebUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[Web " + name + "] sends: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[Web " + name + "] notification: " + msg);
    }
}

public class MediatorDemo6 {

    public static void main(String[] args) {
        ChatMediator mediator = new NotificationMediator();

        User m1 = new MobileUser(mediator, "MobileUser1");
        User w1 = new WebUser(mediator, "WebUser1");

        mediator.registerUser(m1);
        mediator.registerUser(w1);

        m1.send("New message received.");
        w1.send("Acknowledged.");
    }
}
