package bridgepatterns7;

public class DiskStorage implements Storage {
    @Override
    public void store(String fileName) {
        System.out.println("Saving " + fileName + " to local disk");
    }
}