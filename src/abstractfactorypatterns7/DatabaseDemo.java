package abstractfactorypatterns7;

public class DatabaseDemo {
    public static void main(String[] args) {
        DbFactory factory = new MySqlFactory(); // or new PostgresFactory()
        DbConnection connection = factory.createConnection();
        DbCommand command = factory.createCommand();

        connection.connect();
        command.execute("SELECT * FROM users");
    }
}