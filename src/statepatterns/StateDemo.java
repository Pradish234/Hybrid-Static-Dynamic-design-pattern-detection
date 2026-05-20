package statepatterns;

public class StateDemo {

    public static void main(String[] args) {

        DocumentContext doc = new DocumentContext();

        System.out.println("=== First publish (Draft → Moderation) ===");
        doc.requestPublish();

        System.out.println("\n=== Second publish (Moderation → Published) ===");
        doc.requestPublish();

        System.out.println("\n=== Third publish (Published, no change) ===");
        doc.requestPublish();
    }
}
