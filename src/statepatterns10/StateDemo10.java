package statepatterns10;

interface LevelState {
    void nextLevel(GameContext ctx);
}

class EasyLevel implements LevelState {
    @Override
    public void nextLevel(GameContext ctx) {
        System.out.println("Easy -> Medium");
        ctx.setState(new MediumLevel());
    }
}

class MediumLevel implements LevelState {
    @Override
    public void nextLevel(GameContext ctx) {
        System.out.println("Medium -> Hard");
        ctx.setState(new HardLevel());
    }
}

class HardLevel implements LevelState {
    @Override
    public void nextLevel(GameContext ctx) {
        System.out.println("Already at hardest level.");
    }
}

class GameContext {

    private LevelState state;

    public GameContext() {
        state = new EasyLevel();
        System.out.println("Initial state: Easy");
    }

    public void setState(LevelState state) {
        this.state = state;
    }

    public void levelUp() {
        state.nextLevel(this);
    }
}

public class StateDemo10 {
    public static void main(String[] args) {
        GameContext game = new GameContext();
        game.levelUp();
        game.levelUp();
        game.levelUp();
    }
}

