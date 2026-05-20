package templatemethodpatterns5;

abstract class Level {
    public final void startLevel() {
        showIntro();
        startMission();
        endLevel();
    }

    protected abstract void showIntro();
    protected abstract void startMission();
    protected abstract void endLevel();
}

class EasyLevel extends Level {
    @Override
    protected void showIntro() {
        System.out.println("Easy Level Intro");
    }

    @Override
    protected void startMission() {
        System.out.println("Easy Mission Started");
    }

    @Override
    protected void endLevel() {
        System.out.println("Easy Level Completed");
    }
}

class HardLevel extends Level {
    @Override
    protected void showIntro() {
        System.out.println("Hard Level Intro");
    }

    @Override
    protected void startMission() {
        System.out.println("Hard Mission Started");
    }

    @Override
    protected void endLevel() {
        System.out.println("Hard Level Completed");
    }
}

public class TemplateDemo5 {
    public static void main(String[] args) {
        Level easy = new EasyLevel();
        easy.startLevel();

        Level hard = new HardLevel();
        hard.startLevel();
    }
}
