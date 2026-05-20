package builderpatterns8;

class PCConfig {
    private String os;
    private String gpu;

    public void setOs(String os) {
        this.os = os;
    }

    public void setGpu(String gpu) {
        this.gpu = gpu;
    }

    public void print() {
        System.out.println("PC with OS=" + os + " and GPU=" + gpu);
    }
}

interface PCBuilder {
    void installOs();
    void installGpu();
    PCConfig getResult();
}

class OfficePCBuilder implements PCBuilder {
    private PCConfig config = new PCConfig();

    public void installOs() {
        config.setOs("Windows 11");
    }

    public void installGpu() {
        config.setGpu("Integrated");
    }

    public PCConfig getResult() {
        return config;
    }
}

class PCDirector {
    private final PCBuilder builder;

    public PCDirector(PCBuilder builder) {
        this.builder = builder;
    }

    public void setupPC() {
        builder.installOs();
        builder.installGpu();
    }
}

public class BuilderDemo8 {
    public static void main(String[] args) {
        PCBuilder builder = new OfficePCBuilder();
        PCDirector director = new PCDirector(builder);

        director.setupPC();
        PCConfig pc = builder.getResult();
        pc.print();
    }
}
