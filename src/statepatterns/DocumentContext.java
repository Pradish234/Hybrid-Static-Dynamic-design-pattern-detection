package statepatterns;

public class DocumentContext {

    private DocumentState state;

    public DocumentContext() {
        // initial state
        this.state = new DraftState();
    }

    public void setState(DocumentState state) {
        this.state = state;
    }

    public void requestPublish() {
        if (state != null) {
            state.publish(this);
        }
    }
}
