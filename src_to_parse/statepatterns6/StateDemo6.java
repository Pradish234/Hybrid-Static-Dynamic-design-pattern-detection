package statepatterns6;

interface SessionState {
    void login(SessionContext ctx);
    void logout(SessionContext ctx);
}

class LoggedOutState implements SessionState {
    @Override
    public void login(SessionContext ctx) {
        System.out.println("LoggedOut -> LoggedIn");
        ctx.setState(new LoggedInState());
    }

    @Override
    public void logout(SessionContext ctx) {
        System.out.println("Already logged out.");
    }
}

class LoggedInState implements SessionState {
    @Override
    public void login(SessionContext ctx) {
        System.out.println("Already logged in.");
    }

    @Override
    public void logout(SessionContext ctx) {
        System.out.println("LoggedIn -> LoggedOut");
        ctx.setState(new LoggedOutState());
    }
}

class SessionContext {

    private SessionState state;

    public SessionContext() {
        state = new LoggedOutState();
        System.out.println("Initial state: LoggedOut");
    }

    public void setState(SessionState state) {
        this.state = state;
    }

    public void login() {
        state.login(this);
    }

    public void logout() {
        state.logout(this);
    }
}

public class StateDemo6 {
    public static void main(String[] args) {
        SessionContext session = new SessionContext();
        session.logout();
        session.login();
        session.login();
        session.logout();
    }
}
