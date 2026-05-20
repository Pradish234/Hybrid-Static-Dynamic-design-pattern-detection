package adapterpatterns6;

public class LegacyCsvLibrary {
    public void writeCsv(String[] flatData) {
        System.out.println("Legacy CSV writer: " + flatData.length + " cells");
    }
}