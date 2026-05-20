package statepatterns;

public class DraftState implements DocumentState {

    @Override
    public void publish(DocumentContext context) {
        System.out.println("DraftState: Moving document to Moderation.");
        context.setState(new ModerationState());
    }
}
