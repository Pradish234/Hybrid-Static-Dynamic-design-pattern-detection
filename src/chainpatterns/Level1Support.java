package chainpatterns;

public class Level1Support extends Handler {

    @Override
    protected boolean process(SupportRequest request) {
        if (request.getSeverity() == 1) {
            System.out.println("Level1Support: Resolved issue: " + request.getIssue());
            return true;
        }
        System.out.println("Level1Support: Cannot handle, passing to next...");
        return false;
    }
}
