package abstractfactorypatterns9;

public class ForestEnemy implements Enemy {
    @Override
    public void attack() {
        System.out.println("Forest bandit attacks!");
    }
}