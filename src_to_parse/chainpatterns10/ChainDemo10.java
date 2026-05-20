package chainpatterns10;

class HelpRequest {
    String category;

    HelpRequest(String category) {
        this.category = category;
    }
}

abstract class HelpDeskHandler {
    protected HelpDeskHandler next;

    public void setNext(HelpDeskHandler next) {
        this.next = next;
    }

    public void handle(HelpRequest req) {
        if (!process(req) && next != null) {
            next.handle(req);
        }
    }

    protected abstract boolean process(HelpRequest req);
}

class ITHandler extends HelpDeskHandler {
    protected boolean process(HelpRequest req) {
        if ("it".equals(req.category)) {
            System.out.println("ITHandler resolved IT issue.");
            return true;
        }
        return false;
    }
}

class HRHandler extends HelpDeskHandler {
    protected boolean process(HelpRequest req) {
        if ("hr".equals(req.category)) {
            System.out.println("HRHandler resolved HR issue.");
            return true;
        }
        return false;
    }
}

class FacilitiesHandler extends HelpDeskHandler {
    protected boolean process(HelpRequest req) {
        System.out.println("FacilitiesHandler handled: " + req.category);
        return true;
    }
}

public class ChainDemo10 {
    public static void main(String[] args) {
        HelpDeskHandler it = new ITHandler();
        HelpDeskHandler hr = new HRHandler();
        HelpDeskHandler fac = new FacilitiesHandler();

        it.setNext(hr);
        hr.setNext(fac);

        it.handle(new HelpRequest("it"));
        it.handle(new HelpRequest("hr"));
        it.handle(new HelpRequest("cleaning"));
    }
}
