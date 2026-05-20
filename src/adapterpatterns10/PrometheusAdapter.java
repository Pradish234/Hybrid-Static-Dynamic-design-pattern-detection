package adapterpatterns10;

public class PrometheusAdapter implements MetricsReporter {

    private final LegacyMetricsClient client;

    public PrometheusAdapter(LegacyMetricsClient client) {
        this.client = client;
    }

    @Override
    public void recordCounter(String name, int value) {
        client.increment(name, value);
    }
}