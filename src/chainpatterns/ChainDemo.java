package chainpatterns;

public class ChainDemo {

    public static void main(String[] args) {

        Handler level1 = new Level1Support();
        Handler level2 = new Level2Support();
        Handler manager = new ManagerSupport();

        // build the chain: level1 -> level2 -> manager
        level1.setNext(level2);
        level2.setNext(manager);

        SupportRequest lowIssue = new SupportRequest("Password reset", 1);
        SupportRequest mediumIssue = new SupportRequest("Email not syncing", 2);
        SupportRequest highIssue = new SupportRequest("System outage", 3);

        System.out.println("=== Low severity request ===");
        level1.handle(lowIssue);

        System.out.println("\n=== Medium severity request ===");
        level1.handle(mediumIssue);

        System.out.println("\n=== High severity request ===");
        level1.handle(highIssue);
    }
}
