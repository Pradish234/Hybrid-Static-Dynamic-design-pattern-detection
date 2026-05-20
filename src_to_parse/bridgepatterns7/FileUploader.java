package bridgepatterns7;

public abstract class FileUploader {
    protected Storage storage;

    protected FileUploader(Storage storage) {
        this.storage = storage;
    }

    public abstract void upload(String file);
}