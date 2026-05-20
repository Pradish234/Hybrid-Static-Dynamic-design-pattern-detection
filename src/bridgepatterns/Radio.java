package bridgepatterns;

public class Radio implements Device {

    private boolean on = false;
    private int volume = 5;

    @Override
    public void turnOn() {
        on = true;
        System.out.println("Radio: turned ON");
    }

    @Override
    public void turnOff() {
        on = false;
        System.out.println("Radio: turned OFF");
    }

    @Override
    public void setVolume(int level) {
        volume = level;
        System.out.println("Radio: volume set to " + volume);
    }

    @Override
    public boolean isOn() {
        return on;
    }
}
