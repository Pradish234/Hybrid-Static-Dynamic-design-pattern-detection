package commandpatterns2;

interface Command {
    void execute();
}

class AudioPlayer {
    public void play() {
        System.out.println("AudioPlayer: play");
    }

    public void pause() {
        System.out.println("AudioPlayer: pause");
    }

    public void stop() {
        System.out.println("AudioPlayer: stop");
    }
}

class PlayCommand implements Command {
    private final AudioPlayer player;

    PlayCommand(AudioPlayer player) {
        this.player = player;
    }

    public void execute() {
        player.play();
    }
}

class PauseCommand implements Command {
    private final AudioPlayer player;

    PauseCommand(AudioPlayer player) {
        this.player = player;
    }

    public void execute() {
        player.pause();
    }
}

class StopCommand implements Command {
    private final AudioPlayer player;

    StopCommand(AudioPlayer player) {
        this.player = player;
    }

    public void execute() {
        player.stop();
    }
}

class PlayerInvoker {
    private Command current;

    public void setCommand(Command current) {
        this.current = current;
    }

    public void press() {
        if (current != null) {
            current.execute();
        }
    }
}

public class CommandDemo2 {
    public static void main(String[] args) {
        AudioPlayer player = new AudioPlayer();
        PlayerInvoker invoker = new PlayerInvoker();

        invoker.setCommand(new PlayCommand(player));
        invoker.press();

        invoker.setCommand(new PauseCommand(player));
        invoker.press();

        invoker.setCommand(new StopCommand(player));
        invoker.press();
    }
}
