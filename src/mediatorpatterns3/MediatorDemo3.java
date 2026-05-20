package mediatorpatterns3;

interface ChatMediator {
    void registerUser(User user);
    void sendMessage(String msg, User from);
}

class ProjectChatMediator implements ChatMediator {

    private java.util.List<User> users = new java.util.ArrayList<>();

    @Override
    public void registerUser(User user) {
        if (user != null && !users.contains(user)) {
            users.add(user);
        }
    }

    @Override
    public void sendMessage(String msg, User from) {
        for (User u : users) {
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

class DeveloperUser extends User {

    public DeveloperUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[Dev " + name + "] sends: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[Dev " + name + "] receives: " + msg);
    }
}

class TesterUser extends User {

    public TesterUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[Tester " + name + "] sends: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[Tester " + name + "] receives: " + msg);
    }
}

public class MediatorDemo3 {

    public static void main(String[] args) {
        ChatMediator mediator = new ProjectChatMediator();

        User dev = new DeveloperUser(mediator, "Dev1");
        User tester = new TesterUser(mediator, "Tester1");

        mediator.registerUser(dev);
        mediator.registerUser(tester);

        dev.send("Code for feature X is ready.");
        tester.send("I will start testing it.");
    }
}
