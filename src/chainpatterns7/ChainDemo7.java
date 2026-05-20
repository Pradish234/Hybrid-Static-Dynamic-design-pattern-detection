package chainpatterns7;

class RegistrationForm {
    String username;
    String password;

    RegistrationForm(String username, String password) {
        this.username = username;
        this.password = password;
    }
}

abstract class Validator {
    protected Validator next;

    public void setNext(Validator next) {
        this.next = next;
    }

    public void validate(RegistrationForm form) {
        if (!process(form) && next != null) {
            next.validate(form);
        }
    }

    protected abstract boolean process(RegistrationForm form);
}

class UsernameValidator extends Validator {
    protected boolean process(RegistrationForm form) {
        if (form.username == null || form.username.length() < 3) {
            System.out.println("UsernameValidator: invalid username.");
            return true;
        }
        return false;
    }
}

class PasswordValidator extends Validator {
    protected boolean process(RegistrationForm form) {
        if (form.password == null || form.password.length() < 6) {
            System.out.println("PasswordValidator: invalid password.");
            return true;
        }
        return false;
    }
}

class FinalValidator extends Validator {
    protected boolean process(RegistrationForm form) {
        System.out.println("FinalValidator: registration accepted for " + form.username);
        return true;
    }
}

public class ChainDemo7 {
    public static void main(String[] args) {
        Validator v1 = new UsernameValidator();
        Validator v2 = new PasswordValidator();
        Validator v3 = new FinalValidator();

        v1.setNext(v2);
        v2.setNext(v3);

        v1.validate(new RegistrationForm("ab", "123456"));
        v1.validate(new RegistrationForm("alice", "123"));
        v1.validate(new RegistrationForm("alice", "123456"));
    }
}
