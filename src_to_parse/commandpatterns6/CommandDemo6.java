package commandpatterns6;

interface Command {
    void execute();
}

class Chef {
    public void cookPizza() {
        System.out.println("Chef: Cooking pizza");
    }

    public void cookPasta() {
        System.out.println("Chef: Cooking pasta");
    }
}

class PizzaOrderCommand implements Command {
    private final Chef chef;

    PizzaOrderCommand(Chef chef) {
        this.chef = chef;
    }

    public void execute() {
        chef.cookPizza();
    }
}

class PastaOrderCommand implements Command {
    private final Chef chef;

    PastaOrderCommand(Chef chef) {
        this.chef = chef;
    }

    public void execute() {
        chef.cookPasta();
    }
}

class Waiter {
    public void takeOrder(Command command) {
        command.execute();
    }
}

public class CommandDemo6 {
    public static void main(String[] args) {
        Chef chef = new Chef();
        Waiter waiter = new Waiter();

        waiter.takeOrder(new PizzaOrderCommand(chef));
        waiter.takeOrder(new PastaOrderCommand(chef));
    }
}
