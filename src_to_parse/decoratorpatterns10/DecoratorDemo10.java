package decoratorpatterns10;

interface Character {
    int getAttack();
}

class BasicWarrior implements Character {
    public int getAttack() {
        return 10;
    }
}

abstract class CharacterDecorator implements Character {
    protected final Character base;

    protected CharacterDecorator(Character base) {
        this.base = base;
    }

    public int getAttack() {
        return base.getAttack();
    }
}

class SwordDecorator extends CharacterDecorator {
    public SwordDecorator(Character base) {
        super(base);
    }

    public int getAttack() {
        return super.getAttack() + 5;
    }
}

class RageDecorator extends CharacterDecorator {
    public RageDecorator(Character base) {
        super(base);
    }

    public int getAttack() {
        return super.getAttack() + 7;
    }
}

public class DecoratorDemo10 {
    public static void main(String[] args) {
        Character c = new BasicWarrior();
        c = new SwordDecorator(c);
        c = new RageDecorator(c);

        System.out.println("Attack value: " + c.getAttack());
    }
}
