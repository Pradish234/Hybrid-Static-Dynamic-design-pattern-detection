package chainpatterns9;

class ErrorContext {
    String code;

    ErrorContext(String code) {
        this.code = code;
    }
}

abstract class ErrorHandler {
    protected ErrorHandler next;

    public void setNext(ErrorHandler next) {
        this.next = next;
    }

    public void handle(ErrorContext ctx) {
        if (!process(ctx) && next != null) {
            next.handle(ctx);
        }
    }

    protected abstract boolean process(ErrorContext ctx);
}

class NotFoundHandler extends ErrorHandler {
    protected boolean process(ErrorContext ctx) {
        if ("404".equals(ctx.code)) {
            System.out.println("NotFoundHandler: handled 404 error");
            return true;
        }
        return false;
    }
}

class ServerErrorHandler extends ErrorHandler {
    protected boolean process(ErrorContext ctx) {
        if ("500".equals(ctx.code)) {
            System.out.println("ServerErrorHandler: handled 500 error");
            return true;
        }
        return false;
    }
}

class DefaultErrorHandler extends ErrorHandler {
    protected boolean process(ErrorContext ctx) {
        System.out.println("DefaultErrorHandler: handled error " + ctx.code);
        return true;
    }
}

public class ChainDemo9 {
    public static void main(String[] args) {
        ErrorHandler h404 = new NotFoundHandler();
        ErrorHandler h500 = new ServerErrorHandler();
        ErrorHandler hDefault = new DefaultErrorHandler();

        h404.setNext(h500);
        h500.setNext(hDefault);

        h404.handle(new ErrorContext("404"));
        h404.handle(new ErrorContext("500"));
        h404.handle(new ErrorContext("401"));
    }
}
