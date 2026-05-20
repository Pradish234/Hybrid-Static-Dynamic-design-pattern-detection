package statepatterns;

public class PublishedState implements DocumentState {

    @Override
    public void publish(DocumentContext context) {
        System.out.println("PublishedState: Document is already published. No further action.");
    }
}
