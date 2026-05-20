package adapterpatterns6;

public class CsvExporterAdapter implements DataExporter {

    private final LegacyCsvLibrary csvLib;

    public CsvExporterAdapter(LegacyCsvLibrary csvLib) {
        this.csvLib = csvLib;
    }

    @Override
    public void export(String[][] table) {
        int rows = table.length;
        int cols = table[0].length;
        String[] flat = new String[rows * cols];
        int k = 0;
        for (String[] row : table) {
            for (String cell : row) {
                flat[k++] = cell;
            }
        }
        csvLib.writeCsv(flat);
    }
}