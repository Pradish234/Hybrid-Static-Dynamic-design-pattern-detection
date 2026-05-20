package abstractfactorypatterns7;

public class MySqlFactory implements DbFactory {
    @Override
    public DbConnection createConnection() {
        return new MySqlConnection();
    }

    @Override
    public DbCommand createCommand() {
        return new MySqlCommand();
    }
}
