package chainpatterns8;

class RequestContext {
    boolean hasToken;
    boolean hasRole;

    RequestContext(boolean hasToken, boolean hasRole) {
        this.hasToken = hasToken;
        this.hasRole = hasRole;
    }
}

abstract class AuthStep {
    protected AuthStep next;

    public void setNext(AuthStep next) {
        this.next = next;
    }

    public void authenticate(RequestContext ctx) {
        if (!process(ctx) && next != null) {
            next.authenticate(ctx);
        }
    }

    protected abstract boolean process(RequestContext ctx);
}

class TokenCheck extends AuthStep {
    protected boolean process(RequestContext ctx) {
        if (!ctx.hasToken) {
            System.out.println("TokenCheck: missing token.");
            return true;
        }
        return false;
    }
}

class RoleCheck extends AuthStep {
    protected boolean process(RequestContext ctx) {
        if (!ctx.hasRole) {
            System.out.println("RoleCheck: unauthorized.");
            return true;
        }
        return false;
    }
}

class AccessGranted extends AuthStep {
    protected boolean process(RequestContext ctx) {
        System.out.println("AccessGranted: user authenticated.");
        return true;
    }
}

public class ChainDemo8 {
    public static void main(String[] args) {
        AuthStep token = new TokenCheck();
        AuthStep role = new RoleCheck();
        AuthStep granted = new AccessGranted();

        token.setNext(role);
        role.setNext(granted);

        token.authenticate(new RequestContext(false, false));
        token.authenticate(new RequestContext(true, false));
        token.authenticate(new RequestContext(true, true));
    }
}
