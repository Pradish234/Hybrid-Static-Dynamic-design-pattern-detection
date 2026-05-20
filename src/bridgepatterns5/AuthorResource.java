package bridgepatterns5;

public class AuthorResource implements Resource {
    @Override
    public String title() {
        return "Gamma et al.";
    }

    @Override
    public String snippet() {
        return "Authors of GoF design patterns.";
    }
}