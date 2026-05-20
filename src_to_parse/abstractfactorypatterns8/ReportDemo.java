package abstractfactorypatterns8;

public class ReportDemo {
    public static void main(String[] args) {
        ReportFactory factory = new HtmlReportFactory(); // or TextReportFactory

        Title title = factory.createTitle();
        Body body = factory.createBody();

        String report = title.format("Sales Report") + "\n" +
                        body.format("Total: 1,000,000 INR");

        System.out.println(report);
    }
}