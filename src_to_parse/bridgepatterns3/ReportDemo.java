package bridgepatterns3;

public class ReportDemo {
    public static void main(String[] args) {
        Report plain = new SalesReport(new PlainTextFormatter());
        plain.print("Sales increased by 10%");

        Report html = new SalesReport(new HtmlFormatter());
        html.print("Sales increased by 10%");
    }
}