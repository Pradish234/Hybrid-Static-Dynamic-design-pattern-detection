package statepatterns7;

interface DownloadState {
    void start(DownloadContext ctx);
}

class NotStartedState implements DownloadState {
    @Override
    public void start(DownloadContext ctx) {
        System.out.println("NotStarted -> InProgress");
        ctx.setState(new InProgressState());
        ctx.start();
    }
}

class InProgressState implements DownloadState {
    @Override
    public void start(DownloadContext ctx) {
        System.out.println("Downloading...");
        ctx.setState(new CompletedState());
    }
}

class CompletedState implements DownloadState {
    @Override
    public void start(DownloadContext ctx) {
        System.out.println("Download already completed.");
    }
}

class DownloadContext {

    private DownloadState state;

    public DownloadContext() {
        state = new NotStartedState();
        System.out.println("Initial state: NotStarted");
    }

    public void setState(DownloadState state) {
        this.state = state;
    }

    public void start() {
        state.start(this);
    }
}

public class StateDemo7 {
    public static void main(String[] args) {
        DownloadContext d = new DownloadContext();
        d.start();
        d.start();
        d.start();
    }
}
