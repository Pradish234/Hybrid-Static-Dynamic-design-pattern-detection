package singletonpatterns7;

class SettingsSingleton {

    private static SettingsSingleton instance;

    private boolean darkModeEnabled;

    private SettingsSingleton() {
        System.out.println("SettingsSingleton: constructor called");
        darkModeEnabled = false;
    }

    public static SettingsSingleton getInstance() {
        if (instance == null) {
            instance = new SettingsSingleton();
        }
        return instance;
    }

    public void enableDarkMode() {
        darkModeEnabled = true;
        System.out.println("Dark mode enabled");
    }

    public void printStatus() {
        System.out.println("Dark mode = " + darkModeEnabled);
    }
}

public class SingletonDemo7 {

    public static void main(String[] args) {
        SettingsSingleton s1 = SettingsSingleton.getInstance();
        s1.printStatus();
        s1.enableDarkMode();

        SettingsSingleton s2 = SettingsSingleton.getInstance();
        s2.printStatus();

        System.out.println("Same instance? " + (s1 == s2));
    }
}
