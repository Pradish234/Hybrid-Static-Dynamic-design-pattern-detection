package mediatorpatterns9;

interface ChatMediator {
    void registerUser(User user);
    void sendMessage(String msg, User from);
}

class AnnouncementMediator implements ChatMediator {

    private java.util.List<User> listeners = new java.util.ArrayList<>();

    @Override
    public void registerUser(User user) {
        if (user != null && !listeners.contains(user)) {
            listeners.add(user);
        }
    }

    @Override
    public void sendMessage(String msg, User from) {
        for (User u : listeners) {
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

class AnnouncerUser extends User {

    public AnnouncerUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[Announcer " + name + "] broadcasts: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[Announcer " + name + "] hears back: " + msg);
    }
}

class ListenerUser extends User {

    public ListenerUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[Listener " + name + "] responds: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[Listener " + name + "] receives: " + msg);
    }
}

public class MediatorDemo9 {

    public static void main(String[] args) {
        ChatMediator mediator = new AnnouncementMediator();

        User announcer = new AnnouncerUser(mediator, "System");
        User l1 = new ListenerUser(mediator, "User1");
        User l2 = new ListenerUser(mediator, "User2");

        mediator.registerUser(announcer);
        mediator.registerUser(l1);
        mediator.registerUser(l2);

        announcer.send("Server maintenance at midnight.");
        l1.send("Thanks for the info.");
    }
}
