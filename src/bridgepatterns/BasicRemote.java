package bridgepatterns;

public class BasicRemote extends Remote {

    private int currentVolume = 10;

    public BasicRemote(Device device) {
        super(device);
    }

    @Override
    public void volumeUp() {
        currentVolume += 1;
        System.out.println("BasicRemote: volume up to " + currentVolume);
        device.setVolume(currentVolume);
    }

    @Override
    public void volumeDown() {
        currentVolume = Math.max(0, currentVolume - 1);
        System.out.println("BasicRemote: volume down to " + currentVolume);
        device.setVolume(currentVolume);
    }
}
