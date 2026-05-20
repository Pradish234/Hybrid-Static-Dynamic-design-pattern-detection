package chainpatterns4;

class Ticket {
    String type;

    Ticket(String type) {
        this.type = type;
    }
}

abstract class TicketHandler {
    protected TicketHandler next;

    public void setNext(TicketHandler next) {
        this.next = next;
    }

    public void handle(Ticket ticket) {
        if (!process(ticket) && next != null) {
            next.handle(ticket);
        }
    }

    protected abstract boolean process(Ticket ticket);
}

class NetworkHandler extends TicketHandler {
    protected boolean process(Ticket ticket) {
        if ("network".equals(ticket.type)) {
            System.out.println("NetworkHandler resolved ticket.");
            return true;
        }
        return false;
    }
}

class DatabaseHandler extends TicketHandler {
    protected boolean process(Ticket ticket) {
        if ("database".equals(ticket.type)) {
            System.out.println("DatabaseHandler resolved ticket.");
            return true;
        }
        return false;
    }
}

class GeneralHandler extends TicketHandler {
    protected boolean process(Ticket ticket) {
        System.out.println("GeneralHandler handled ticket of type: " + ticket.type);
        return true;
    }
}

public class ChainDemo4 {
    public static void main(String[] args) {
        TicketHandler net = new NetworkHandler();
        TicketHandler db = new DatabaseHandler();
        TicketHandler general = new GeneralHandler();

        net.setNext(db);
        db.setNext(general);

        net.handle(new Ticket("network"));
        net.handle(new Ticket("database"));
        net.handle(new Ticket("other"));
    }
}
