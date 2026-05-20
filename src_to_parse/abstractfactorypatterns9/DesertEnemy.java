package abstractfactorypatterns9;

public class DesertEnemy implements Enemy {
    @Override
    public void attack() {
        System.out.println("Desert raider attacks!");
    }
}
