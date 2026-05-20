package templatemethodpatterns10;

abstract class InstallerWizard {
    public final void install() {
        checkSystemRequirements();
        copyFiles();
        configureSystem();
        finish();
    }

    protected abstract void checkSystemRequirements();
    protected abstract void copyFiles();
    protected abstract void configureSystem();

    protected void finish() {
        System.out.println("Installation finished successfully.");
    }
}

class WindowsInstaller extends InstallerWizard {
    @Override
    protected void checkSystemRequirements() {
        System.out.println("Checking Windows system requirements.");
    }

    @Override
    protected void copyFiles() {
        System.out.println("Copying files to Program Files directory.");
    }

    @Override
    protected void configureSystem() {
        System.out.println("Configuring Windows registry and shortcuts.");
    }
}

class LinuxInstaller extends InstallerWizard {
    @Override
    protected void checkSystemRequirements() {
        System.out.println("Checking Linux system requirements.");
    }

    @Override
    protected void copyFiles() {
        System.out.println("Copying files to /opt directory.");
    }

    @Override
    protected void configureSystem() {
        System.out.println("Configuring config files in /etc.");
    }
}

public class TemplateDemo10 {
    public static void main(String[] args) {
        InstallerWizard win = new WindowsInstaller();
        win.install();

        InstallerWizard linux = new LinuxInstaller();
        linux.install();
    }
}
