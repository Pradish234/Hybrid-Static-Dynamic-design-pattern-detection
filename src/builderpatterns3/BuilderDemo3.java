package builderpatterns3;

class Computer {
    private String cpu;
    private String ram;
    private String storage;

    public void setCpu(String cpu) {
        this.cpu = cpu;
    }

    public void setRam(String ram) {
        this.ram = ram;
    }

    public void setStorage(String storage) {
        this.storage = storage;
    }

    public void printConfig() {
        System.out.println("Computer: CPU=" + cpu + ", RAM=" + ram + ", Storage=" + storage);
    }
}

interface ComputerBuilder {
    void buildCpu();
    void buildRam();
    void buildStorage();
    Computer getResult();
}

class GamingComputerBuilder implements ComputerBuilder {
    private Computer computer = new Computer();

    public void buildCpu() {
        computer.setCpu("Ryzen 7");
    }

    public void buildRam() {
        computer.setRam("16GB");
    }

    public void buildStorage() {
        computer.setStorage("1TB SSD");
    }

    public Computer getResult() {
        return computer;
    }
}

class ComputerDirector {
    private final ComputerBuilder builder;

    public ComputerDirector(ComputerBuilder builder) {
        this.builder = builder;
    }

    public void assembleComputer() {
        builder.buildCpu();
        builder.buildRam();
        builder.buildStorage();
    }
}

public class BuilderDemo3 {
    public static void main(String[] args) {
        ComputerBuilder builder = new GamingComputerBuilder();
        ComputerDirector director = new ComputerDirector(builder);

        director.assembleComputer();
        Computer pc = builder.getResult();
        pc.printConfig();
    }
}
