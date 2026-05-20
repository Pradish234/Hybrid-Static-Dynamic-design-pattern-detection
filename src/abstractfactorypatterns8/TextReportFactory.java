package abstractfactorypatterns8;

public class TextReportFactory implements ReportFactory {
    @Override
    public Title createTitle() {
        return new TextTitle();
    }

    @Override
    public Body createBody() {
        return new TextBody();
    }
}