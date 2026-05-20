package adapterpatterns7;

public class DigitalThermometer implements TemperatureReader {
    @Override
    public double readCelsius() {
        System.out.println("Reading from digital thermometer");
        return 25.0;
    }
}