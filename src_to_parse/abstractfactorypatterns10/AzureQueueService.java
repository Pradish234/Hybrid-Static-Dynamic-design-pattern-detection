package abstractfactorypatterns10;

public class AzureQueueService implements QueueService {
    @Override
    public void send(String message) {
        System.out.println("Sending message to Azure Queue: " + message);
    }
}