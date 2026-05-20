package commandpatterns4;

interface Command {
    void execute();
}

class Fan {
    public void start() {
        System.out.println("Fan started");
    }

    public void stop() {
        System.out.println("Fan stopped");
    }
}

class FanOnCommand implements Command {
    private final Fan fan;

    FanOnCommand(Fan fan) {
        this.fan = fan;
    }

    public void execute() {
        fan.start();
    }
}

class FanOffCommand implements Command {
    private final Fan fan;

    FanOffCommand(Fan fan) {
        this.fan = fan;
    }

    public void execute() {
        fan.stop();
    }
}

class Switch {
    private Command onCommand;
    private Command offCommand;

    public void setOnCommand(Command onCommand) {
        this.onCommand = onCommand;
    }

    public void setOffCommand(Command offCommand) {
        this.offCommand = offCommand;
    }

    public void pressOn() {
        if (onCommand != null) {
            onCommand.execute();
        }
    }

    public void pressOff() {
        if (offCommand != null) {
            offCommand.execute();
        }
    }
}

public class CommandDemo4 {
    public static void main(String[] args) {
        Fan fan = new Fan();
        Switch sw = new Switch();

        sw.setOnCommand(new FanOnCommand(fan));
        sw.setOffCommand(new FanOffCommand(fan));

        sw.pressOn();
        sw.pressOff();
    }
}
