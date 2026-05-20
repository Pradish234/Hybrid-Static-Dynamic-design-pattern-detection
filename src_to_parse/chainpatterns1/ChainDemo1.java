package chainpatterns1;

abstract class SupportHandler {
    protected SupportHandler next;

    public void setNext(SupportHandler next) {
        this.next = next;
    }

    public void handle(int level, String message) {
        if (!process(level, message) && next != null) {
            next.handle(level, message);
        }
    }

    protected abstract boolean process(int level, String message);
}

class BasicSupport extends SupportHandler {
    @Override
    protected boolean process(int level, String message) {
        if (level == 1) {
            System.out.println("BasicSupport handled: " + message);
            return true;
        }
        return false;
    }
}

class AdvancedSupport extends SupportHandler {
    @Override
    protected boolean process(int level, String message) {
        if (level == 2) {
            System.out.println("AdvancedSupport handled: " + message);
            return true;
        }
        return false;
    }
}

class ManagerSupport extends SupportHandler {
    @Override
    protected boolean process(int level, String message) {
        if (level >= 3) {
            System.out.println("ManagerSupport handled: " + message);
            return true;
        }
        return false;
    }
}

public class ChainDemo1 {
    public static void main(String[] args) {
        SupportHandler basic = new BasicSupport();
        SupportHandler advanced = new AdvancedSupport();
        SupportHandler manager = new ManagerSupport();

        basic.setNext(advanced);
        advanced.setNext(manager);

        basic.handle(1, "Password reset");
        basic.handle(2, "Software installation");
        basic.handle(3, "Production outage");
    }
}
