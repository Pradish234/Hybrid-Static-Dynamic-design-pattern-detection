package bridgepatterns5;

public class SimpleView extends View {

    public SimpleView(Resource resource) {
        super(resource);
    }

    @Override
    public void show() {
        System.out.println(resource.title() + " - " + resource.snippet());
    }
}