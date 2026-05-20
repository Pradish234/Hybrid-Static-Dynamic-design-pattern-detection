package abstractfactorypatterns7;

public interface DbFactory {
    DbConnection createConnection();
    DbCommand createCommand();
}