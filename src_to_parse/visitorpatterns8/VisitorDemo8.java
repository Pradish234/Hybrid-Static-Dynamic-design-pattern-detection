package visitorpatterns8;

interface ItemElement {
    int accept(ShoppingCartVisitor visitor);
}

interface ShoppingCartVisitor {
    int visit(FlightTicket ticket);
    int visit(HotelBooking booking);
}

class FlightTicket implements ItemElement {
    private final int price;
    private final String airline;

    public FlightTicket(int price, String airline) {
        this.price = price;
        this.airline = airline;
    }

    public int getPrice() {
        return price;
    }

    public String getAirline() {
        return airline;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class HotelBooking implements ItemElement {
    private final int nightlyRate;
    private final int nights;

    public HotelBooking(int nightlyRate, int nights) {
        this.nightlyRate = nightlyRate;
        this.nights = nights;
    }

    public int getNightlyRate() {
        return nightlyRate;
    }

    public int getNights() {
        return nights;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class TravelCostVisitor implements ShoppingCartVisitor {
    @Override
    public int visit(FlightTicket ticket) {
        System.out.println("Flight " + ticket.getAirline()
                + " cost = " + ticket.getPrice());
        return ticket.getPrice();
    }

    @Override
    public int visit(HotelBooking booking) {
        int cost = booking.getNightlyRate() * booking.getNights();
        System.out.println("Hotel cost = " + cost);
        return cost;
    }
}

public class VisitorDemo8 {

    private static int totalTravelCost(ItemElement[] elements, ShoppingCartVisitor visitor) {
        int total = 0;
        for (ItemElement e : elements) {
            total += e.accept(visitor);
        }
        return total;
    }

    public static void main(String[] args) {
        ItemElement[] items = new ItemElement[] {
            new FlightTicket(8000, "Indigo"),
            new HotelBooking(2000, 3),
            new FlightTicket(6000, "AirIndia")
        };

        ShoppingCartVisitor visitor = new TravelCostVisitor();
        int total = totalTravelCost(items, visitor);
        System.out.println("Total travel cost = " + total);
    }
}
