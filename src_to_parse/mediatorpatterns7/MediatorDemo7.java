package mediatorpatterns7;

interface ChatMediator {
    void registerUser(User user);
    void sendMessage(String msg, User from);
}

class TeamMediator implements ChatMediator {

    private java.util.List<User> members = new java.util.ArrayList<>();

    @Override
    public void registerUser(User user) {
        if (user != null && !members.contains(user)) {
            members.add(user);
        }
    }

    @Override
    public void sendMessage(String msg, User from) {
        for (User u : members) {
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

class TeamMemberUser extends User {

    public TeamMemberUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[Member " + name + "] sends: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[Member " + name + "] receives: " + msg);
    }
}

public class MediatorDemo7 {

    public static void main(String[] args) {
        ChatMediator mediator = new TeamMediator();

        User m1 = new TeamMemberUser(mediator, "A");
        User m2 = new TeamMemberUser(mediator, "B");

        mediator.registerUser(m1);
        mediator.registerUser(m2);

        m1.send("Let's review the code.");
        m2.send("Sure, I'll start with module 1.");
    }
}
