package abstractfactorypatterns9;

public class WorldDemo {
    public static void main(String[] args) {
        WorldFactory factory = new ForestWorldFactory(); // or DesertWorldFactory
        Terrain terrain = factory.createTerrain();
        Enemy enemy = factory.createEnemy();

        terrain.describe();
        enemy.attack();
    }
}