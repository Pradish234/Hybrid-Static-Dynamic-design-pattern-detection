package proxypatterns10;

interface ChatServer {
    void sendMessage(String msg);
}

class RealChatServer implements ChatServer {

    @Override
    public void sendMessage(String msg) {
        System.out.println("RealChatServer: " + msg);
    }
}

class ChatServerProxy implements ChatServer {

    private RealChatServer server = new RealChatServer();

    @Override
    public void sendMessage(String msg) {
        System.out.println("ChatServerProxy: filtering message");

        if (msg.contains("badword")) {
            System.out.println("Message blocked");
        } else {
            server.sendMessage(msg);
        }
    }
}

public class ProxyDemo10 {

    public static void main(String[] args) {
        ChatServer server = new ChatServerProxy();
        server.sendMessage("Hello!");
        server.sendMessage("This contains badword inside.");
    }
}
