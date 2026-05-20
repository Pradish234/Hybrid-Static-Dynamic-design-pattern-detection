package abstractfactorypatterns10;

public class AzureCloudFactory implements CloudFactory {
    @Override
    public BlobStorage createBlobStorage() {
        return new AzureBlobStorage();
    }

    @Override
    public QueueService createQueueService() {
        return new AzureQueueService();
    }
}