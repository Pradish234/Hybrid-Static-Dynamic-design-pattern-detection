package facadepatterns2;

class CPU {
    public void freeze() {
        System.out.println("CPU: freeze");
    }

    public void jump(long position) {
        System.out.println("CPU: jump to " + position);
    }

    public void execute() {
        System.out.println("CPU: execute instructions");
    }
}

class Memory {
    public void load(long position, byte[] data) {
        System.out.println("Memory: load data at " + position + " (size=" + data.length + ")");
    }
}

class HardDrive {
    public byte[] read(long lba, int size) {
        System.out.println("HardDrive: read " + size + " bytes from " + lba);
        return new byte[size];
    }
}

class ComputerFacade {
    private final CPU cpu;
    private final Memory memory;
    private final HardDrive hardDrive;

    public ComputerFacade(CPU cpu, Memory memory, HardDrive hardDrive) {
        this.cpu = cpu;
        this.memory = memory;
        this.hardDrive = hardDrive;
    }

    public void start() {
        System.out.println("=== Starting computer ===");
        cpu.freeze();
        byte[] bootData = hardDrive.read(0, 1024);
        memory.load(0, bootData);
        cpu.jump(0);
        cpu.execute();
    }
}

public class FacadeDemo2 {
    public static void main(String[] args) {
        CPU cpu = new CPU();
        Memory mem = new Memory();
        HardDrive hd = new HardDrive();

        ComputerFacade computer = new ComputerFacade(cpu, mem, hd);
        computer.start();
    }
}
