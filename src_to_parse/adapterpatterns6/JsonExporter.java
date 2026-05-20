package adapterpatterns6;

public class JsonExporter implements DataExporter {
    @Override
    public void export(String[][] table) {
        System.out.println("Exporting as JSON with " + table.length + " rows");
    }
}