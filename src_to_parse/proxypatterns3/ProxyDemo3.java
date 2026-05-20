package proxypatterns3;

interface Service {
    void execute();
}

class RealService implements Service {

    @Override
    public void execute() {
        System.out.println("RealService: Executing sensitive operation");
    }
}

class SecureProxy implements Service {

    private RealService service = new RealService();
    private String userRole;

    public SecureProxy(String role) {
        this.userRole = role;
    }

    @Override
    public void execute() {
        System.out.println("SecureProxy: checking permissions");

        if ("ADMIN".equals(userRole)) {
            service.execute();
        } else {
            System.out.println("Access denied. ADMIN role required.");
        }
    }
}

public class ProxyDemo3 {

    public static void main(String[] args) {
        Service s1 = new SecureProxy("GUEST");
        s1.execute();

        Service s2 = new SecureProxy("ADMIN");
        s2.execute();
    }
}
