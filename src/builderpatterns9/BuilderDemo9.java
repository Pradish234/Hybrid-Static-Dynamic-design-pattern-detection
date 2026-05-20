package builderpatterns9;

class TravelPackage {
    private String transport;
    private String hotel;

    public void setTransport(String transport) {
        this.transport = transport;
    }

    public void setHotel(String hotel) {
        this.hotel = hotel;
    }

    public void details() {
        System.out.println("Travel package: " + transport + " + " + hotel);
    }
}

interface TravelBuilder {
    void selectTransport();
    void selectHotel();
    TravelPackage getResult();
}

class BudgetTravelBuilder implements TravelBuilder {
    private TravelPackage pkg = new TravelPackage();

    public void selectTransport() {
        pkg.setTransport("Train");
    }

    public void selectHotel() {
        pkg.setHotel("3-star hotel");
    }

    public TravelPackage getResult() {
        return pkg;
    }
}

class TravelAgent {
    private final TravelBuilder builder;

    public TravelAgent(TravelBuilder builder) {
        this.builder = builder;
    }

    public void createPackage() {
        builder.selectTransport();
        builder.selectHotel();
    }
}

public class BuilderDemo9 {
    public static void main(String[] args) {
        TravelBuilder builder = new BudgetTravelBuilder();
        TravelAgent agent = new TravelAgent(builder);

        agent.createPackage();
        TravelPackage pkg = builder.getResult();
        pkg.details();
    }
}
