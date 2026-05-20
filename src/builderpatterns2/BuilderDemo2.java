package builderpatterns2;

class House {
    private String walls;
    private String roof;

    public void setWalls(String walls) {
        this.walls = walls;
    }

    public void setRoof(String roof) {
        this.roof = roof;
    }

    public void describe() {
        System.out.println("House with " + walls + " walls and " + roof + " roof.");
    }
}

interface HouseBuilder {
    void buildWalls();
    void buildRoof();
    House getResult();
}

class WoodenHouseBuilder implements HouseBuilder {
    private House house = new House();

    @Override
    public void buildWalls() {
        house.setWalls("wooden");
    }

    @Override
    public void buildRoof() {
        house.setRoof("shingled");
    }

    @Override
    public House getResult() {
        return house;
    }
}

class ConstructionEngineer {
    private final HouseBuilder builder;

    public ConstructionEngineer(HouseBuilder builder) {
        this.builder = builder;
    }

    public void constructHouse() {
        builder.buildWalls();
        builder.buildRoof();
    }
}

public class BuilderDemo2 {
    public static void main(String[] args) {
        HouseBuilder builder = new WoodenHouseBuilder();
        ConstructionEngineer engineer = new ConstructionEngineer(builder);

        engineer.constructHouse();
        House house = builder.getResult();
        house.describe();
    }
}
