package abstractfactorypatterns10;

public class AwsCloudFactory implements CloudFactory {
    @Override
    public BlobStorage createBlobStorage() {
        return new AwsBlobStorage();
    }

    @Override
    public QueueService createQueueService() {
        return new AwsQueueService();
    }
}