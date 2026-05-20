package bridgepatterns5;

public class BookResource implements Resource {
    @Override
    public String title() {
        return "Design Patterns";
    }

    @Override
    public String snippet() {
        return "A catalog of reusable OO patterns.";
    }
}