package chainpatterns;

public class Level2Support extends Handler {

    @Override
    protected boolean process(SupportRequest request) {
        if (request.getSeverity() == 2) {
            System.out.println("Level2Support: Resolved issue: " + request.getIssue());
            return true;
        }
        System.out.println("Level2Support: Cannot handle, passing to next...");
        return false;
    }
}
