package statepatterns1;

interface DocumentState {
    void publish(DocumentContext ctx);
}

class DraftState implements DocumentState {
    @Override
    public void publish(DocumentContext ctx) {
        System.out.println("Draft -> Moderation");
        ctx.setState(new ModerationState());
    }
}

class ModerationState implements DocumentState {
    @Override
    public void publish(DocumentContext ctx) {
        System.out.println("Moderation -> Published");
        ctx.setState(new PublishedState());
    }
}

class PublishedState implements DocumentState {
    @Override
    public void publish(DocumentContext ctx) {
        System.out.println("Already published. No further transition.");
    }
}

class DocumentContext {

    private DocumentState state;

    public DocumentContext() {
        this.state = new DraftState();
        System.out.println("Initial state: Draft");
    }

    public void setState(DocumentState state) {
        this.state = state;
    }

    public void requestPublish() {
        state.publish(this);
    }
}

public class StateDemo1 {
    public static void main(String[] args) {
        DocumentContext doc = new DocumentContext();
        doc.requestPublish();  // Draft -> Moderation
        doc.requestPublish();  // Moderation -> Published
        doc.requestPublish();  // Already published
    }
}
