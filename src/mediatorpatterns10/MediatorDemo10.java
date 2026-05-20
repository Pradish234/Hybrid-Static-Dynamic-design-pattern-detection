package mediatorpatterns10;

interface ChatMediator {
    void registerUser(User user);
    void sendMessage(String msg, User from);
}

class GroupChatMediator implements ChatMediator {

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

class GroupUser extends User {

    public GroupUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[GroupUser " + name + "] sends: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[GroupUser " + name + "] receives: " + msg);
    }
}

public class MediatorDemo10 {

    public static void main(String[] args) {
        ChatMediator mediator = new GroupChatMediator();

        User u1 = new GroupUser(mediator, "A");
        User u2 = new GroupUser(mediator, "B");
        User u3 = new GroupUser(mediator, "C");

        mediator.registerUser(u1);
        mediator.registerUser(u2);
        mediator.registerUser(u3);

        u1.send("Hi all!");
        u3.send("Hello!");
    }
}
