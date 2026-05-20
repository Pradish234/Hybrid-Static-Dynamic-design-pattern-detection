package adapterpatterns9;

public class ReportDemo {
    public static void main(String[] args) {
        ReportSender http = new HttpReportSender();
        http.sendReport("Daily stats");

        ReportSender email = new EmailServiceAdapter(new LegacyEmailService());
        email.sendReport("Weekly stats");
    }
}