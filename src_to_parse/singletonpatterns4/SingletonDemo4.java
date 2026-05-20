package singletonpatterns4;

class ConfigManager {

    private static final ConfigManager INSTANCE = new ConfigManager();

    private String appName = "MyApp";
    private String version = "1.0";

    private ConfigManager() {
        System.out.println("ConfigManager: constructor called");
    }

    public static ConfigManager getInstance() {
        return INSTANCE;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String name) {
        this.appName = name;
    }

    public String getVersion() {
        return version;
    }
}

public class SingletonDemo4 {

    public static void main(String[] args) {
        ConfigManager c1 = ConfigManager.getInstance();
        System.out.println(c1.getAppName() + " v" + c1.getVersion());

        c1.setAppName("NewApp");

        ConfigManager c2 = ConfigManager.getInstance();
        System.out.println(c2.getAppName() + " v" + c2.getVersion());

        System.out.println("Same instance? " + (c1 == c2));
    }
}
