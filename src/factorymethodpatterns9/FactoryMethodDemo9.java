package factorymethodpatterns9;

interface Report {
    void print();
}

class SummaryReport implements Report {
    @Override
    public void print() {
        System.out.println("SummaryReport: printing summary report");
    }
}

class DetailedReport implements Report {
    @Override
    public void print() {
        System.out.println("DetailedReport: printing detailed report");
    }
}

abstract class ReportCreator {
    public abstract Report createReport();

    public void showReport() {
        Report r = createReport();
        r.print();
    }
}

class SummaryReportCreator extends ReportCreator {
    @Override
    public Report createReport() {
        Report r = new SummaryReport();
        r.print();
        return r;
    }
}

class DetailedReportCreator extends ReportCreator {
    @Override
    public Report createReport() {
        Report r = new DetailedReport();
        r.print();
        return r;
    }
}

public class FactoryMethodDemo9 {
    public static void main(String[] args) {
        ReportCreator summary = new SummaryReportCreator();
        ReportCreator detailed = new DetailedReportCreator();

        summary.showReport();
        detailed.showReport();
    }
}
