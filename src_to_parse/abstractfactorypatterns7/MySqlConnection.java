package abstractfactorypatterns7;

public class MySqlConnection implements DbConnection {
    @Override
    public void connect() {
        System.out.println("Connecting to MySQL");
    }
}
