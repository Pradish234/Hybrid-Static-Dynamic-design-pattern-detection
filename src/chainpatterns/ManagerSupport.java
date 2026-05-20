package chainpatterns;

public class ManagerSupport extends Handler {

    @Override
    protected boolean process(SupportRequest request) {
        if (request.getSeverity() >= 3) {
            System.out.println("ManagerSupport: Resolved critical issue: " + request.getIssue());
            return true;
        }
        System.out.println("ManagerSupport: Cannot handle this request.");
        return false;
    }
}
