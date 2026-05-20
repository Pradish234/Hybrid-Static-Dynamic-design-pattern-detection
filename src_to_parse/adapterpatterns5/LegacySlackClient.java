package adapterpatterns5;

public class LegacySlackClient {
    public void postToChannel(String channel, String text) {
        System.out.println("Posting to #" + channel + ": " + text);
    }
}