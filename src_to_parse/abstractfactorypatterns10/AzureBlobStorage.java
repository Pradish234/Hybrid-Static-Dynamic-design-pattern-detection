package abstractfactorypatterns10;

public class AzureBlobStorage implements BlobStorage {
    @Override
    public void upload(String fileName) {
        System.out.println("Uploading " + fileName + " to Azure Blob");
    }
}