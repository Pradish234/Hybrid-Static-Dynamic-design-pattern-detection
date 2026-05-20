package adapterpatterns9;

public class EmailServiceAdapter implements ReportSender {

    private final LegacyEmailService emailService;

    public EmailServiceAdapter(LegacyEmailService emailService) {
        this.emailService = emailService;
    }

    @Override
    public void sendReport(String content) {
        emailService.sendMail("Report", content);
    }
}