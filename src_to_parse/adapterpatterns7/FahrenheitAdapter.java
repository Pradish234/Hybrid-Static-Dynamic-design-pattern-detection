package adapterpatterns7;

public class FahrenheitAdapter implements TemperatureReader {

    private final LegacyFahrenheitSensor sensor;

    public FahrenheitAdapter(LegacyFahrenheitSensor sensor) {
        this.sensor = sensor;
    }

    @Override
    public double readCelsius() {
        double f = sensor.readFahrenheit();
        return (f - 32) * 5.0 / 9.0;
    }
}