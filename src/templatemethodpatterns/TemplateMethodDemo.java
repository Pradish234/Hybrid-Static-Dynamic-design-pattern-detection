package templatemethodpatterns;

public class TemplateMethodDemo {

    public static void main(String[] args) {

        System.out.println("=== Playing Chess Game ===");
        Game chess = new ChessGame();
        chess.play();

        System.out.println("\n=== Playing Football Game ===");
        Game football = new FootballGame();
        football.play();
    }
}
