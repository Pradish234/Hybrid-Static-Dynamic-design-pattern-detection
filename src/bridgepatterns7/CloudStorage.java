package bridgepatterns7;

public class CloudStorage implements Storage {
    @Override
    public void store(String fileName) {
        System.out.println("Uploading " + fileName + " to cloud");
    }
}
