package mediatorpatterns1;

interface ChatMediator {
    void registerUser(User user);
    void sendMessage(String message, User fromUser);
}

class ChatRoomMediator implements ChatMediator {

    private java.util.List<User> users = new java.util.ArrayList<>();

    @Override
    public void registerUser(User user) {
        if (user != null && !users.contains(user)) {
            users.add(user);
        }
    }

    @Override
    public void sendMessage(String message, User fromUser) {
        for (User u : users) {
            if (u != fromUser) {
                u.receive(message);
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

    public abstract void send(String message);
    public abstract void receive(String message);

    public String getName() {
        return name;
    }
}

class ConcreteUser extends User {

    public ConcreteUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String message) {
        System.out.println(name + " sends: " + message);
        mediator.sendMessage(message, this);
    }

    @Override
    public void receive(String message) {
        System.out.println(name + " receives: " + message);
    }
}

public class MediatorDemo1 {

    public static void main(String[] args) {
        ChatMediator mediator = new ChatRoomMediator();

        User u1 = new ConcreteUser(mediator, "Alice");
        User u2 = new ConcreteUser(mediator, "Bob");
        User u3 = new ConcreteUser(mediator, "Charlie");

        mediator.registerUser(u1);
        mediator.registerUser(u2);
        mediator.registerUser(u3);

        u1.send("Hello everyone!");
        u2.send("Hi Alice!");
    }
}
