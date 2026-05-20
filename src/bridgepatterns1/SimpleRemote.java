package bridgepatterns1;

public class SimpleRemote extends RemoteControl {

    private boolean on = false;

    public SimpleRemote(Device device) {
        super(device);
    }

    @Override
    public void togglePower() {
        if (on) {
            device.turnOff();
        } else {
            device.turnOn();
        }
        on = !on;
    }
}