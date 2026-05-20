package mediatorpatterns2;

interface ChatMediator {
    void registerUser(User user);
    void sendMessage(String message, User fromUser);
}

class SupportChatMediator implements ChatMediator {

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
}

class CustomerUser extends User {

    public CustomerUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String message) {
        System.out.println("[Customer " + name + "] says: " + message);
        mediator.sendMessage(message, this);
    }

    @Override
    public void receive(String message) {
        System.out.println("[Customer " + name + "] receives: " + message);
    }
}

class SupportAgentUser extends User {

    public SupportAgentUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String message) {
        System.out.println("[Agent " + name + "] replies: " + message);
        mediator.sendMessage(message, this);
    }

    @Override
    public void receive(String message) {
        System.out.println("[Agent " + name + "] sees: " + message);
    }
}

public class MediatorDemo2 {

    public static void main(String[] args) {
        ChatMediator mediator = new SupportChatMediator();

        User customer = new CustomerUser(mediator, "Pradish");
        User agent1 = new SupportAgentUser(mediator, "Agent1");
        User agent2 = new SupportAgentUser(mediator, "Agent2");

        mediator.registerUser(customer);
        mediator.registerUser(agent1);
        mediator.registerUser(agent2);

        customer.send("I need help with my order.");
        agent1.send("I will help you with that.");
    }
}
