package chainpatterns6;

class Email {
    String content;

    Email(String content) {
        this.content = content;
    }
}

abstract class EmailFilter {
    protected EmailFilter next;

    public void setNext(EmailFilter next) {
        this.next = next;
    }

    public void filter(Email email) {
        if (!process(email) && next != null) {
            next.filter(email);
        }
    }

    protected abstract boolean process(Email email);
}

class KeywordFilter extends EmailFilter {
    protected boolean process(Email email) {
        if (email.content.contains("win money")) {
            System.out.println("KeywordFilter: marked as spam.");
            return true;
        }
        return false;
    }
}

class LinkFilter extends EmailFilter {
    protected boolean process(Email email) {
        if (email.content.contains("http://")) {
            System.out.println("LinkFilter: suspicious links detected.");
            return true;
        }
        return false;
    }
}

class DefaultInbox extends EmailFilter {
    protected boolean process(Email email) {
        System.out.println("DefaultInbox: delivered email -> " + email.content);
        return true;
    }
}

public class ChainDemo6 {
    public static void main(String[] args) {
        EmailFilter f1 = new KeywordFilter();
        EmailFilter f2 = new LinkFilter();
        EmailFilter f3 = new DefaultInbox();

        f1.setNext(f2);
        f2.setNext(f3);

        f1.filter(new Email("Hello, you can win money now!"));
        f1.filter(new Email("Check this out: http://example.com"));
        f1.filter(new Email("Team meeting at 5 PM"));
    }
}
