package adapterpatterns10;

public class LegacyMetricsClient {
    public void increment(String key, int amount) {
        System.out.println("Legacy metrics: " + key + " +" + amount);
    }
}
