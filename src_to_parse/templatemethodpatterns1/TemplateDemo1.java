package templatemethodpatterns1;

abstract class Game {
    public final void play() {
        initialize();
        startPlay();
        endPlay();
    }

    protected abstract void initialize();
    protected abstract void startPlay();
    protected abstract void endPlay();
}

class ChessGame extends Game {
    @Override
    protected void initialize() {
        System.out.println("Chess Game Initialized.");
    }

    @Override
    protected void startPlay() {
        System.out.println("Chess Game Started.");
    }

    @Override
    protected void endPlay() {
        System.out.println("Chess Game Finished.");
    }
}

class FootballGame extends Game {
    @Override
    protected void initialize() {
        System.out.println("Football Game Initialized.");
    }

    @Override
    protected void startPlay() {
        System.out.println("Football Game Started.");
    }

    @Override
    protected void endPlay() {
        System.out.println("Football Game Finished.");
    }
}

public class TemplateDemo1 {
    public static void main(String[] args) {
        Game chess = new ChessGame();
        chess.play();

        Game football = new FootballGame();
        football.play();
    }
}
