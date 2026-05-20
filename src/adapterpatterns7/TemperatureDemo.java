package adapterpatterns7;

public class TemperatureDemo {
    public static void main(String[] args) {
        TemperatureReader digital = new DigitalThermometer();
        System.out.println("Digital: " + digital.readCelsius());

        TemperatureReader legacy = new FahrenheitAdapter(new LegacyFahrenheitSensor());
        System.out.println("Legacy (adapted): " + legacy.readCelsius());
    }
}