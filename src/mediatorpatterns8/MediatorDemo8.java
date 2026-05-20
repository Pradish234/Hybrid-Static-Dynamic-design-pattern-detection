package mediatorpatterns8;

interface ChatMediator {
    void registerUser(User user);
    void sendMessage(String msg, User from);
}

class OfficeChatMediator implements ChatMediator {

    private java.util.List<User> staff = new java.util.ArrayList<>();

    @Override
    public void registerUser(User user) {
        if (user != null && !staff.contains(user)) {
            staff.add(user);
        }
    }

    @Override
    public void sendMessage(String msg, User from) {
        for (User u : staff) {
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

class EmployeeUser extends User {

    public EmployeeUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[Employee " + name + "] sends: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[Employee " + name + "] receives: " + msg);
    }
}

public class MediatorDemo8 {

    public static void main(String[] args) {
        ChatMediator mediator = new OfficeChatMediator();

        User e1 = new EmployeeUser(mediator, "John");
        User e2 = new EmployeeUser(mediator, "Sara");
        User e3 = new EmployeeUser(mediator, "Liam");

        mediator.registerUser(e1);
        mediator.registerUser(e2);
        mediator.registerUser(e3);

        e1.send("Meeting at 3 PM.");
        e3.send("Okay, noted.");
    }
}
