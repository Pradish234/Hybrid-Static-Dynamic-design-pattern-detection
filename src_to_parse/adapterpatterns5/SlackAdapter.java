package adapterpatterns5;

public class SlackAdapter implements Notifier {

    private final LegacySlackClient slackClient;
    private final String channel;

    public SlackAdapter(LegacySlackClient slackClient, String channel) {
        this.slackClient = slackClient;
        this.channel = channel;
    }

    @Override
    public void send(String message) {
        slackClient.postToChannel(channel, message);
    }
}