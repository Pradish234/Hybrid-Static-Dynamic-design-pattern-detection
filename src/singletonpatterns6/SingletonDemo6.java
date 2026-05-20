package singletonpatterns6;

class ServiceRegistry {

    private static final ServiceRegistry INSTANCE = new ServiceRegistry();

    private String registeredService;

    private ServiceRegistry() {
        System.out.println("ServiceRegistry: constructor called");
    }

    public static ServiceRegistry getInstance() {
        return INSTANCE;
    }

    public void register(String serviceName) {
        this.registeredService = serviceName;
        System.out.println("Registered service: " + serviceName);
    }

    public void printService() {
        System.out.println("Current service: " + registeredService);
    }
}

public class SingletonDemo6 {

    public static void main(String[] args) {
        ServiceRegistry r1 = ServiceRegistry.getInstance();
        r1.register("EmailService");

        ServiceRegistry r2 = ServiceRegistry.getInstance();
        r2.printService();

        System.out.println("Same instance? " + (r1 == r2));
    }
}
