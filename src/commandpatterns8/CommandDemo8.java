package commandpatterns8;

interface Command {
    void execute();
}

class SmartTv {
    public void turnOn() {
        System.out.println("TV ON");
    }

    public void turnOff() {
        System.out.println("TV OFF");
    }

    public void mute() {
        System.out.println("TV MUTED");
    }
}

class TvOnCommand implements Command {
    private final SmartTv tv;

    TvOnCommand(SmartTv tv) {
        this.tv = tv;
    }

    public void execute() {
        tv.turnOn();
    }
}

class TvOffCommand implements Command {
    private final SmartTv tv;

    TvOffCommand(SmartTv tv) {
        this.tv = tv;
    }

    public void execute() {
        tv.turnOff();
    }
}

class TvMuteCommand implements Command {
    private final SmartTv tv;

    TvMuteCommand(SmartTv tv) {
        this.tv = tv;
    }

    public void execute() {
        tv.mute();
    }
}

class TvRemote {
    public void press(Command command) {
        command.execute();
    }
}

public class CommandDemo8 {
    public static void main(String[] args) {
        SmartTv tv = new SmartTv();
        TvRemote remote = new TvRemote();

        remote.press(new TvOnCommand(tv));
        remote.press(new TvMuteCommand(tv));
        remote.press(new TvOffCommand(tv));
    }
}
