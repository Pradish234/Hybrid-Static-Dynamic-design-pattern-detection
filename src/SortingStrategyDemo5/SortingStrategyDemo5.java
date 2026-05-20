package SortingStrategyDemo5;

interface TravelStrategy {
    void travel(String from, String to);
}

class BusTravelStrategy implements TravelStrategy {
    @Override
    public void travel(String from, String to) {
        System.out.println("Travelling from " + from + " to " + to + " by BUS.");
    }
}

class TrainTravelStrategy implements TravelStrategy {
    @Override
    public void travel(String from, String to) {
        System.out.println("Travelling from " + from + " to " + to + " by TRAIN.");
    }
}

class TravelContext {
    private TravelStrategy strategy;

    public TravelContext(TravelStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(TravelStrategy strategy) {
        this.strategy = strategy;
    }

    public void go(String from, String to) {
        strategy.travel(from, to);
    }
}

public class SortingStrategyDemo5 {
    public static void main(String[] args) {
        TravelContext context = new TravelContext(new BusTravelStrategy());
        context.go("Kochi", "Trivandrum");

        context.setStrategy(new TrainTravelStrategy());
        context.go("Kochi", "Chennai");
    }
}
