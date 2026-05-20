package adapterpatterns10;

public class SimpleMetricsReporter implements MetricsReporter {
    @Override
    public void recordCounter(String name, int value) {
        System.out.println("Counter " + name + " = " + value);
    }
}