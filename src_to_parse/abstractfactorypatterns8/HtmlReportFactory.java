package abstractfactorypatterns8;

public class HtmlReportFactory implements ReportFactory {
    @Override
    public Title createTitle() {
        return new HtmlTitle();
    }

    @Override
    public Body createBody() {
        return new HtmlBody();
    }
}