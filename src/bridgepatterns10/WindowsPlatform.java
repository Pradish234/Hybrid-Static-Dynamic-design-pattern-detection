package bridgepatterns10;

public class WindowsPlatform implements Platform {
    @Override
    public void drawButton(String caption) {
        System.out.println("Windows button: " + caption);
    }
}