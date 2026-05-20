package bridgepatterns10;

public abstract class Button {
    protected Platform platform;

    protected Button(Platform platform) {
        this.platform = platform;
    }

    public abstract void click();
}