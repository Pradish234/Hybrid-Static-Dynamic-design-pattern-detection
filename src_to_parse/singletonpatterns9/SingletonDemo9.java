package singletonpatterns9;

class AuditTrail {

    private static final AuditTrail INSTANCE = new AuditTrail();

    private int actions = 0;

    private AuditTrail() {
        System.out.println("AuditTrail: constructor called");
    }

    public static AuditTrail getInstance() {
        return INSTANCE;
    }

    public void record(String action) {
        actions++;
        System.out.println("Audit[" + actions + "]: " + action);
    }
}

public class SingletonDemo9 {

    public static void main(String[] args) {
        AuditTrail a1 = AuditTrail.getInstance();
        a1.record("User logged in");
        a1.record("User updated profile");

        AuditTrail a2 = AuditTrail.getInstance();
        a2.record("User logged out");

        System.out.println("Same instance? " + (a1 == a2));
    }
}
