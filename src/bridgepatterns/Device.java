package bridgepatterns;

public interface Device {
    void turnOn();
    void turnOff();
    void setVolume(int level);
    boolean isOn();
}
