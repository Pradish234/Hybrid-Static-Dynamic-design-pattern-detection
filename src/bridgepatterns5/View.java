package bridgepatterns5;

public abstract class View {
    protected Resource resource;

    protected View(Resource resource) {
        this.resource = resource;
    }

    public abstract void show();
}