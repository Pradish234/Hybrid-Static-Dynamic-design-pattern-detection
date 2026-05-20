package bridgepatterns10;

public class SubmitButton extends Button {

    public SubmitButton(Platform platform) {
        super(platform);
    }

    @Override
    public void click() {
        platform.drawButton("Submit clicked");
    }
}
