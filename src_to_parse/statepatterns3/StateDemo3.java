package statepatterns3;

interface LightState {
    void change(TrafficLightContext ctx);
}

class RedState implements LightState {
    @Override
    public void change(TrafficLightContext ctx) {
        System.out.println("Red -> Green");
        ctx.setState(new GreenState());
    }
}

class GreenState implements LightState {
    @Override
    public void change(TrafficLightContext ctx) {
        System.out.println("Green -> Yellow");
        ctx.setState(new YellowState());
    }
}

class YellowState implements LightState {
    @Override
    public void change(TrafficLightContext ctx) {
        System.out.println("Yellow -> Red");
        ctx.setState(new RedState());
    }
}

class TrafficLightContext {

    private LightState state;

    public TrafficLightContext() {
        state = new RedState();
        System.out.println("Initial state: Red");
    }

    public void setState(LightState state) {
        this.state = state;
    }

    public void change() {
        state.change(this);
    }
}

public class StateDemo3 {
    public static void main(String[] args) {
        TrafficLightContext light = new TrafficLightContext();
        light.change();
        light.change();
        light.change();
        light.change();
    }
}
