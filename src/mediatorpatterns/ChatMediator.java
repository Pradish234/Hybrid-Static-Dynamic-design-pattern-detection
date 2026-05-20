package mediatorpatterns;

public interface ChatMediator {
    void sendMessage(String message, User sender);
    void registerUser(User user);
}
