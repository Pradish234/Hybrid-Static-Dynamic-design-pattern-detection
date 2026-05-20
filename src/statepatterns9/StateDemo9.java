package statepatterns9;

interface DoorState {
    void open(DoorContext ctx);
    void close(DoorContext ctx);
}

class ClosedState implements DoorState {
    @Override
    public void open(DoorContext ctx) {
        System.out.println("Closed -> Open");
        ctx.setState(new OpenState());
    }

    @Override
    public void close(DoorContext ctx) {
        System.out.println("Door already closed.");
    }
}

class OpenState implements DoorState {
    @Override
    public void open(DoorContext ctx) {
        System.out.println("Door already open.");
    }

    @Override
    public void close(DoorContext ctx) {
        System.out.println("Open -> Closed");
        ctx.setState(new ClosedState());
    }
}

class DoorContext {

    private DoorState state;

    public DoorContext() {
        state = new ClosedState();
        System.out.println("Initial state: Closed");
    }

    public void setState(DoorState state) {
        this.state = state;
    }

    public void open() {
        state.open(this);
    }

    public void close() {
        state.close(this);
    }
}

public class StateDemo9 {
    public static void main(String[] args) {
        DoorContext door = new DoorContext();
        door.open();
        door.open();
        door.close();
        door.close();
    }
}
