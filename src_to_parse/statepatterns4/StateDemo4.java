package statepatterns4;

interface PlayerState {
    void play(AudioPlayerContext ctx);
    void pause(AudioPlayerContext ctx);
}

class StoppedState implements PlayerState {
    @Override
    public void play(AudioPlayerContext ctx) {
        System.out.println("Stopped -> Playing");
        ctx.setState(new PlayingState());
    }

    @Override
    public void pause(AudioPlayerContext ctx) {
        System.out.println("Cannot pause. Player is stopped.");
    }
}

class PlayingState implements PlayerState {
    @Override
    public void play(AudioPlayerContext ctx) {
        System.out.println("Already playing.");
    }

    @Override
    public void pause(AudioPlayerContext ctx) {
        System.out.println("Playing -> Paused");
        ctx.setState(new PausedState());
    }
}

class PausedState implements PlayerState {
    @Override
    public void play(AudioPlayerContext ctx) {
        System.out.println("Paused -> Playing");
        ctx.setState(new PlayingState());
    }

    @Override
    public void pause(AudioPlayerContext ctx) {
        System.out.println("Already paused.");
    }
}

class AudioPlayerContext {

    private PlayerState state;

    public AudioPlayerContext() {
        state = new StoppedState();
        System.out.println("Initial state: Stopped");
    }

    public void setState(PlayerState state) {
        this.state = state;
    }

    public void pressPlay() {
        state.play(this);
    }

    public void pressPause() {
        state.pause(this);
    }
}

public class StateDemo4 {
    public static void main(String[] args) {
        AudioPlayerContext player = new AudioPlayerContext();
        player.pressPlay();
        player.pressPause();
        player.pressPlay();
        player.pressPause();
    }
}
