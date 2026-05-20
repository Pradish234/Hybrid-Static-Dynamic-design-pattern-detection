package bridgepatterns3;

public class SalesReport extends Report {

    public SalesReport(Formatter formatter) {
        super(formatter);
    }

    @Override
    public void print(String body) {
        String out = formatter.format("Sales Report", body);
        System.out.println(out);
    }
}