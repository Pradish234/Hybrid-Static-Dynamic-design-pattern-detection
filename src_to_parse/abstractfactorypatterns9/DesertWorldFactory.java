package abstractfactorypatterns9;

public class DesertWorldFactory implements WorldFactory {
    @Override
    public Terrain createTerrain() {
        return new DesertTerrain();
    }

    @Override
    public Enemy createEnemy() {
        return new DesertEnemy();
    }
}