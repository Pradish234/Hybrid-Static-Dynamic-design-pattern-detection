package adapterpatterns10;

public interface MetricsReporter {
    void recordCounter(String name, int value);
}