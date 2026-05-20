package bridgepatterns;

public class BridgeDemo {

    public static void main(String[] args) {

        Device tv = new Tv();
        Device radio = new Radio();

        Remote basicTvRemote = new BasicRemote(tv);
        Remote advancedRadioRemote = new AdvancedRemote(radio);

        System.out.println("=== Control TV with BasicRemote ===");
        basicTvRemote.togglePower();
        basicTvRemote.volumeUp();
        basicTvRemote.volumeDown();
        basicTvRemote.togglePower();

        System.out.println("\n=== Control Radio with AdvancedRemote ===");
        advancedRadioRemote.togglePower();
        advancedRadioRemote.volumeUp();
        advancedRadioRemote.volumeDown();

        if (advancedRadioRemote instanceof AdvancedRemote) {
            ((AdvancedRemote) advancedRadioRemote).mute();
        }
        advancedRadioRemote.togglePower();
    }
}
