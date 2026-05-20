package facadepatterns9;

class DataFetcher {
    public void fetch() {
        System.out.println("DataFetcher: fetching data");
    }
}

class DataFormatter {
    public void format() {
        System.out.println("DataFormatter: formatting data");
    }
}

class PdfExporter {
    public void export() {
        System.out.println("PdfExporter: exporting as PDF");
    }
}

class ReportFacade {
    private final DataFetcher fetcher;
    private final DataFormatter formatter;
    private final PdfExporter exporter;

    public ReportFacade(DataFetcher fetcher,
                        DataFormatter formatter,
                        PdfExporter exporter) {
        this.fetcher = fetcher;
        this.formatter = formatter;
        this.exporter = exporter;
    }

    public void generateReport() {
        System.out.println("=== Generating report ===");
        fetcher.fetch();
        formatter.format();
        exporter.export();
    }
}

public class FacadeDemo9 {
    public static void main(String[] args) {
        DataFetcher df = new DataFetcher();
        DataFormatter fmt = new DataFormatter();
        PdfExporter exp = new PdfExporter();

        ReportFacade facade = new ReportFacade(df, fmt, exp);
        facade.generateReport();
    }
}
