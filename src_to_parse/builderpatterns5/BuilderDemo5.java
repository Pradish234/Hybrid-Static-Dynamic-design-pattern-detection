package builderpatterns5;

class Report {
    private String title;
    private String body;

    public void setTitle(String title) {
        this.title = title;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public void print() {
        System.out.println("Report Title: " + title);
        System.out.println("Report Body: " + body);
    }
}

interface ReportBuilder {
    void buildTitle();
    void buildBody();
    Report getResult();
}

class SimpleReportBuilder implements ReportBuilder {
    private Report report = new Report();

    public void buildTitle() {
        report.setTitle("Monthly Status");
    }

    public void buildBody() {
        report.setBody("All systems operational.");
    }

    public Report getResult() {
        return report;
    }
}

class ReportDirector {
    private final ReportBuilder builder;

    public ReportDirector(ReportBuilder builder) {
        this.builder = builder;
    }

    public void createReport() {
        builder.buildTitle();
        builder.buildBody();
    }
}

public class BuilderDemo5 {
    public static void main(String[] args) {
        ReportBuilder builder = new SimpleReportBuilder();
        ReportDirector director = new ReportDirector(builder);

        director.createReport();
        Report report = builder.getResult();
        report.print();
    }
}
