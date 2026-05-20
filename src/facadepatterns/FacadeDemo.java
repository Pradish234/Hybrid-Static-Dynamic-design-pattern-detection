package facadepatterns;

public class FacadeDemo {

    public static void main(String[] args) {

        Amplifier amp     = new Amplifier();
        DvdPlayer dvd     = new DvdPlayer();
        Projector projector = new Projector();

        HomeTheaterFacade homeTheater = new HomeTheaterFacade(amp, dvd, projector);

        System.out.println("=== Start movie session ===");
        homeTheater.watchMovie("Inception");

        System.out.println("\n=== End movie session ===");
        homeTheater.endMovie();
    }
}
