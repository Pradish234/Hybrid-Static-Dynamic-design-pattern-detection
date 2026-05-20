package abstractfactorypatterns7;

public class PostgresCommand implements DbCommand {
    @Override
    public void execute(String query) {
        System.out.println("Executing PostgreSQL query: " + query);
    }
}