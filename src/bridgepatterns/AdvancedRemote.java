package bridgepatterns;

public class AdvancedRemote extends Remote {

    private int currentVolume = 15;

    public AdvancedRemote(Device device) {
        super(device);
    }

    @Override
    public void volumeUp() {
        currentVolume += 5;
        System.out.println("AdvancedRemote: volume up fast to " + currentVolume);
        device.setVolume(currentVolume);
    }

    @Override
    public void volumeDown() {
        currentVolume = Math.max(0, currentVolume - 5);
        System.out.println("AdvancedRemote: volume down fast to " + currentVolume);
        device.setVolume(currentVolume);
    }

    public void mute() {
        currentVolume = 0;
        System.out.println("AdvancedRemote: mute (volume = 0)");
        device.setVolume(currentVolume);
    }
}
