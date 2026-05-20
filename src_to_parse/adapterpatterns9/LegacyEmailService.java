package adapterpatterns9;

public class LegacyEmailService {
    public void sendMail(String subject, String body) {
        System.out.println("Sending LEGACY email: " + subject + " | " + body);
    }
}
