package abstractfactorypatterns10;

public class AwsBlobStorage implements BlobStorage {
    @Override
    public void upload(String fileName) {
        System.out.println("Uploading " + fileName + " to AWS S3");
    }
}