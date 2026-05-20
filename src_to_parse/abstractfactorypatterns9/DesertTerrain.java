package abstractfactorypatterns9;

public class DesertTerrain implements Terrain {
    @Override
    public void describe() {
        System.out.println("Hot desert with sand dunes");
    }
}