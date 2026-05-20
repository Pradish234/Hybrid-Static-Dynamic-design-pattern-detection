package abstractfactorypatterns7;

public class PostgresConnection implements DbConnection {
    @Override
    public void connect() {
        System.out.println("Connecting to PostgreSQL");
    }
}