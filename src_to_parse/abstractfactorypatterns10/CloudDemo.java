package abstractfactorypatterns10;

public class CloudDemo {
    public static void main(String[] args) {
        CloudFactory factory = new AwsCloudFactory(); // or AzureCloudFactory
        BlobStorage storage = factory.createBlobStorage();
        QueueService queue = factory.createQueueService();

        storage.upload("report.pdf");
        queue.send("Upload completed");
    }
}