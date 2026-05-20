package adapterpatterns9;

public class HttpReportSender implements ReportSender {
    @Override
    public void sendReport(String content) {
        System.out.println("Sending report over HTTP: " + content);
    }
}
