package builderpatterns4;

class Car {
    private String engine;
    private String transmission;

    public void setEngine(String engine) {
        this.engine = engine;
    }

    public void setTransmission(String transmission) {
        this.transmission = transmission;
    }

    public void show() {
        System.out.println("Car with " + engine + " engine and " + transmission + " transmission.");
    }
}

interface CarBuilder {
    void buildEngine();
    void buildTransmission();
    Car getResult();
}

class SportsCarBuilder implements CarBuilder {
    private Car car = new Car();

    public void buildEngine() {
        car.setEngine("V8");
    }

    public void buildTransmission() {
        car.setTransmission("Automatic");
    }

    public Car getResult() {
        return car;
    }
}

class CarDirector {
    private final CarBuilder builder;

    public CarDirector(CarBuilder builder) {
        this.builder = builder;
    }

    public void constructCar() {
        builder.buildEngine();
        builder.buildTransmission();
    }
}

public class BuilderDemo4 {
    public static void main(String[] args) {
        CarBuilder builder = new SportsCarBuilder();
        CarDirector director = new CarDirector(builder);

        director.constructCar();
        Car car = builder.getResult();
        car.show();
    }
}
