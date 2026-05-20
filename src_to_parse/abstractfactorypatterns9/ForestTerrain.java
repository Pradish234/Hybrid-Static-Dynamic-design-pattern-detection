package abstractfactorypatterns9;

public class ForestTerrain implements Terrain {
    @Override
    public void describe() {
        System.out.println("Dense forest with tall trees");
    }
}