package abstractfactorypatterns9;

public class ForestWorldFactory implements WorldFactory {
    @Override
    public Terrain createTerrain() {
        return new ForestTerrain();
    }

    @Override
    public Enemy createEnemy() {
        return new ForestEnemy();
    }
}