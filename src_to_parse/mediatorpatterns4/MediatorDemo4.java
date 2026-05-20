package mediatorpatterns4;

interface ChatMediator {
    void registerUser(User user);
    void sendMessage(String msg, User from);
}

class ClassroomMediator implements ChatMediator {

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

class TeacherUser extends User {

    public TeacherUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[Teacher " + name + "] announces: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[Teacher " + name + "] sees: " + msg);
    }
}

class StudentUser extends User {

    public StudentUser(ChatMediator mediator, String name) {
        super(mediator, name);
    }

    @Override
    public void send(String msg) {
        System.out.println("[Student " + name + "] asks: " + msg);
        mediator.sendMessage(msg, this);
    }

    @Override
    public void receive(String msg) {
        System.out.println("[Student " + name + "] hears: " + msg);
    }
}

public class MediatorDemo4 {

    public static void main(String[] args) {
        ChatMediator mediator = new ClassroomMediator();

        User teacher = new TeacherUser(mediator, "Prof. Rao");
        User s1 = new StudentUser(mediator, "Arjun");
        User s2 = new StudentUser(mediator, "Meera");

        mediator.registerUser(teacher);
        mediator.registerUser(s1);
        mediator.registerUser(s2);

        teacher.send("Exam is on Friday.");
        s1.send("Will there be negative marking?");
    }
}
