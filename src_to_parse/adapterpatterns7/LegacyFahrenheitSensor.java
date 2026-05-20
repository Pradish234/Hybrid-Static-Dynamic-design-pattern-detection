package adapterpatterns7;

public class LegacyFahrenheitSensor {
    public double readFahrenheit() {
        System.out.println("Reading from legacy Fahrenheit sensor");
        return 77.0;
    }
}
