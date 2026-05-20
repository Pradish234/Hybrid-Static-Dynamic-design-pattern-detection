package bridgepatterns10;

public class LinuxPlatform implements Platform {
    @Override
    public void drawButton(String caption) {
        System.out.println("Linux button: " + caption);
    }
}
