package statepatterns;

public class ModerationState implements DocumentState {

    @Override
    public void publish(DocumentContext context) {
        System.out.println("ModerationState: Approving document and publishing.");
        context.setState(new PublishedState());
    }
}
