package adapterpatterns10;

public class MetricsDemo {
    public static void main(String[] args) {
        MetricsReporter simple = new SimpleMetricsReporter();
        simple.recordCounter("requests", 10);

        MetricsReporter adapted = new PrometheusAdapter(new LegacyMetricsClient());
        adapted.recordCounter("errors", 2);
    }
}