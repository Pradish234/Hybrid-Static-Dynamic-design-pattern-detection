package proxypatterns7;

interface Request {
    void send();
}

class RealRequest implements Request {

    private String endpoint;

    public RealRequest(String endpoint) {
        this.endpoint = endpoint;
        System.out.println("Connecting to server: " + endpoint);
    }

    @Override
    public void send() {
        System.out.println("Sending request to: " + endpoint);
    }
}

class RequestProxy implements Request {

    private RealRequest realRequest;
    private String endpoint;

    public RequestProxy(String endpoint) {
        this.endpoint = endpoint;
    }

    @Override
    public void send() {
        if (realRequest == null) {
            realRequest = new RealRequest(endpoint);
        }
        realRequest.send();
    }
}

public class ProxyDemo7 {

    public static void main(String[] args) {
        Request req = new RequestProxy("api/login");
        req.send();
        req.send();
    }
}
