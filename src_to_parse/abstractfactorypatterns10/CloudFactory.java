package abstractfactorypatterns10;

public interface CloudFactory {
    BlobStorage createBlobStorage();
    QueueService createQueueService();
}
