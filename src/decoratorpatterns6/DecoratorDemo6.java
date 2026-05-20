package decoratorpatterns6;

interface Ticket {
    double price();
}

class BasicTicket implements Ticket {
    public double price() {
        return 100.0;
    }
}

abstract class TicketDecorator implements Ticket {
    protected final Ticket ticket;

    protected TicketDecorator(Ticket ticket) {
        this.ticket = ticket;
    }

    public double price() {
        return ticket.price();
    }
}

class MealDecorator extends TicketDecorator {
    public MealDecorator(Ticket ticket) {
        super(ticket);
    }

    public double price() {
        return super.price() + 30.0;
    }
}

class SeatUpgradeDecorator extends TicketDecorator {
    public SeatUpgradeDecorator(Ticket ticket) {
        super(ticket);
    }

    public double price() {
        return super.price() + 50.0;
    }
}

public class DecoratorDemo6 {
    public static void main(String[] args) {
        Ticket t = new BasicTicket();
        t = new MealDecorator(t);
        t = new SeatUpgradeDecorator(t);
        System.out.println("Final ticket price: " + t.price());
    }
}
