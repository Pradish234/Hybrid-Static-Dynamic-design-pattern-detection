package chainpatterns;

public abstract class Handler {

    protected Handler next;  // next handler in the chain

    public void setNext(Handler next) {
        this.next = next;
    }

    public void handle(SupportRequest request) {
        if (!process(request) && next != null) {
            next.handle(request);
        }
    }

    // return true if handled here, false to pass along
    protected abstract boolean process(SupportRequest request);
}
