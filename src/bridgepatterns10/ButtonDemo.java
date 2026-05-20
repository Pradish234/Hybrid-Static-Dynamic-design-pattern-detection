package bridgepatterns10;

public class ButtonDemo {
    public static void main(String[] args) {
        Button winButton = new SubmitButton(new WindowsPlatform());
        winButton.click();

        Button linuxButton = new SubmitButton(new LinuxPlatform());
        linuxButton.click();
    }
}