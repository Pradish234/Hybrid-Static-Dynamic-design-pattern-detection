package mediatorpatterns5;

interface ChatMediator {
    void registerUser(User user);
    void sendMessage(String msg, User from);
}

class GameLobbyMediator implements ChatMediator {

    private java.util.List<User> players = new java.util.ArrayList<>();

    @Override
    public void registerUser(User user) {
        if (user != null && !players.contains(user)) {
            players.add(user);
        }
    }

    @Override
    public void sendMessage(String msg, User from) {
        for (User p : players) {
            if (p != from) {
                p.receive(msg);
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

class PlayerUser extends User {

    public PlayerUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[Player " + name + "] says: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[Player " + name + "] hears: " + msg);
    }
}

public class MediatorDemo5 {

    public static void main(String[] args) {
        ChatMediator mediator = new GameLobbyMediator();

        User p1 = new PlayerUser(mediator, "Player1");
        User p2 = new PlayerUser(mediator, "Player2");
        User p3 = new PlayerUser(mediator, "Player3");

        mediator.registerUser(p1);
        mediator.registerUser(p2);
        mediator.registerUser(p3);

        p1.send("Ready for the match?");
        p2.send("Yes, let's start!");
    }
}
