package templatemethodpatterns;

public class ChessGame extends Game {

    @Override
    protected void initialize() {
        System.out.println("Chess: Initializing chess board and pieces.");
    }

    @Override
    protected void startPlay() {
        System.out.println("Chess: Game started. White moves first.");
    }

    @Override
    protected void endPlay() {
        System.out.println("Chess: Game over. Checkmate!");
    }
}
