package abstractfactorypatterns10;

public class AwsQueueService implements QueueService {
    @Override
    public void send(String message) {
        System.out.println("Sending message to AWS SQS: " + message);
    }
}