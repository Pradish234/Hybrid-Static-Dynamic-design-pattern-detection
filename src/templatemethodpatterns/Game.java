package templatemethodpatterns;

public abstract class Game {

    // template method - defines the skeleton of the algorithm
    public final void play() {
        initialize();
        startPlay();
        endPlay();
    }

    protected abstract void initialize();
    protected abstract void startPlay();
    protected abstract void endPlay();
}
