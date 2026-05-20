package bridgepatterns;

public class Tv implements Device {

    private boolean on = false;
    private int volume = 10;

    @Override
    public void turnOn() {
        on = true;
        System.out.println("TV: turned ON");
    }

    @Override
    public void turnOff() {
        on = false;
        System.out.println("TV: turned OFF");
    }

    @Override
    public void setVolume(int level) {
        volume = level;
        System.out.println("TV: volume set to " + volume);
    }

    @Override
    public boolean isOn() {
        return on;
    }
}
