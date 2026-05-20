package bridgepatterns7;

public class ImageUploader extends FileUploader {

    public ImageUploader(Storage storage) {
        super(storage);
    }

    @Override
    public void upload(String file) {
        System.out.println("Processing image file: " + file);
        storage.store(file);
    }
}