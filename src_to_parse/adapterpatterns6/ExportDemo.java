package adapterpatterns6;

public class ExportDemo {
    public static void main(String[] args) {
        String[][] table = {
                {"id", "name"},
                {"1", "Alice"},
                {"2", "Bob"}
        };

        DataExporter json = new JsonExporter();
        json.export(table);

        DataExporter csv = new CsvExporterAdapter(new LegacyCsvLibrary());
        csv.export(table);
    }
}