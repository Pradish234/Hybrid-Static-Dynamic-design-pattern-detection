package templatemethodpatterns;

public class FootballGame extends Game {

    @Override
    protected void initialize() {
        System.out.println("Football: Warming up players and setting up the field.");
    }

    @Override
    protected void startPlay() {
        System.out.println("Football: Kickoff! The match has begun.");
    }

    @Override
    protected void endPlay() {
        System.out.println("Football: Match finished. Whistle blown.");
    }
}
