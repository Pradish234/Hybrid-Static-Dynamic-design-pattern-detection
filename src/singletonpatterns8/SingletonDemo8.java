package singletonpatterns8;

class ConnectionPool {

    private static final ConnectionPool INSTANCE = new ConnectionPool();

    private int availableConnections = 3;

    private ConnectionPool() {
        System.out.println("ConnectionPool: constructor called");
    }

    public static ConnectionPool getInstance() {
        return INSTANCE;
    }

    public void getConnection() {
        if (availableConnections > 0) {
            availableConnections--;
            System.out.println("Got connection. Remaining: " + availableConnections);
        } else {
            System.out.println("No connections available");
        }
    }

    public void releaseConnection() {
        availableConnections++;
        System.out.println("Released connection. Available: " + availableConnections);
    }
}

public class SingletonDemo8 {

    public static void main(String[] args) {
        ConnectionPool p1 = ConnectionPool.getInstance();
        p1.getConnection();
        p1.getConnection();

        ConnectionPool p2 = ConnectionPool.getInstance();
        p2.getConnection();
        p2.releaseConnection();

        System.out.println("Same instance? " + (p1 == p2));
    }
}
