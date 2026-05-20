package facadepatterns1;

class Amplifier {
    public void on() {
        System.out.println("Amplifier: ON");
    }

    public void setVolume(int level) {
        System.out.println("Amplifier: volume set to " + level);
    }

    public void off() {
        System.out.println("Amplifier: OFF");
    }
}

class DvdPlayer {
    public void on() {
        System.out.println("DVD Player: ON");
    }

    public void play(String movie) {
        System.out.println("DVD Player: playing \"" + movie + "\"");
    }

    public void stop() {
        System.out.println("DVD Player: STOP");
    }

    public void off() {
        System.out.println("DVD Player: OFF");
    }
}

class Projector {
    public void on() {
        System.out.println("Projector: ON");
    }

    public void setWideScreenMode() {
        System.out.println("Projector: widescreen mode");
    }

    public void off() {
        System.out.println("Projector: OFF");
    }
}

class HomeTheaterFacade {
    private final Amplifier amp;
    private final DvdPlayer dvd;
    private final Projector projector;

    public HomeTheaterFacade(Amplifier amp, DvdPlayer dvd, Projector projector) {
        this.amp = amp;
        this.dvd = dvd;
        this.projector = projector;
    }

    public void watchMovie(String movie) {
        System.out.println("=== Get ready to watch a movie ===");
        amp.on();
        amp.setVolume(7);
        projector.on();
        projector.setWideScreenMode();
        dvd.on();
        dvd.play(movie);
    }

    public void endMovie() {
        System.out.println("=== Shutting movie theater down ===");
        dvd.stop();
        dvd.off();
        projector.off();
        amp.off();
    }
}

public class FacadeDemo1 {
    public static void main(String[] args) {
        Amplifier amp = new Amplifier();
        DvdPlayer dvd = new DvdPlayer();
        Projector projector = new Projector();

        HomeTheaterFacade facade = new HomeTheaterFacade(amp, dvd, projector);
        facade.watchMovie("Interstellar");
        facade.endMovie();
    }
}
