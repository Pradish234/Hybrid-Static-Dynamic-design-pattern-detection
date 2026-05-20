package decoratorpatterns;

public abstract class NotifierDecorator implements INotifier {

    protected INotifier wrappedNotifier;

    public NotifierDecorator(INotifier wrappedNotifier) {
        this.wrappedNotifier = wrappedNotifier;
    }

    @Override
    public void send(String message) {
        // delegate to wrapped component
        if (wrappedNotifier != null) {
            wrappedNotifier.send(message);
        }
    }
}
