package commandpatterns;

public class CommandDemo {

    public static void main(String[] args) {

        Light livingRoomLight = new Light("Living Room");
        Light kitchenLight    = new Light("Kitchen");

        Command livingRoomOn  = new LightOnCommand(livingRoomLight);
        Command livingRoomOff = new LightOffCommand(livingRoomLight);

        Command kitchenOn     = new LightOnCommand(kitchenLight);
        Command kitchenOff    = new LightOffCommand(kitchenLight);

        RemoteControl remote = new RemoteControl();

        System.out.println("=== Living Room ON ===");
        remote.setCommand(livingRoomOn);
        remote.pressButton();

        System.out.println("\n=== Living Room OFF ===");
        remote.setCommand(livingRoomOff);
        remote.pressButton();

        System.out.println("\n=== Kitchen ON ===");
        remote.setCommand(kitchenOn);
        remote.pressButton();

        System.out.println("\n=== Kitchen OFF ===");
        remote.setCommand(kitchenOff);
        remote.pressButton();
    }
}
