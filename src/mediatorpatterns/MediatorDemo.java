package mediatorpatterns;

public class MediatorDemo {

    public static void main(String[] args) {

        ChatMediator mediator = new ChatRoomMediator();

        User alice = new ConcreteUser(mediator, "Alice");
        User bob   = new ConcreteUser(mediator, "Bob");
        User charlie = new ConcreteUser(mediator, "Charlie");

        mediator.registerUser(alice);
        mediator.registerUser(bob);
        mediator.registerUser(charlie);

        System.out.println("=== Alice sends ===");
        alice.send("Hi everyone!");

        System.out.println("\n=== Bob sends ===");
        bob.send("Hello Alice and Charlie!");
    }
}
