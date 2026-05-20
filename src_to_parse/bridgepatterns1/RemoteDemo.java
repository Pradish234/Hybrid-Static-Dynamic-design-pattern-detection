package bridgepatterns1;

public class RemoteDemo {
    public static void main(String[] args) {
        RemoteControl tvRemote = new SimpleRemote(new TV());
        tvRemote.togglePower();
        tvRemote.togglePower();

        RemoteControl radioRemote = new SimpleRemote(new Radio());
        radioRemote.togglePower();
    }
}
