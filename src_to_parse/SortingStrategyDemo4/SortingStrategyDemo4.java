package SortingStrategyDemo4;

interface CompressionStrategy {
    void compress(String fileName);
}

class ZipCompressionStrategy implements CompressionStrategy {
    @Override
    public void compress(String fileName) {
        System.out.println("Compressing " + fileName + " using ZIP");
    }
}

class RarCompressionStrategy implements CompressionStrategy {
    @Override
    public void compress(String fileName) {
        System.out.println("Compressing " + fileName + " using RAR");
    }
}

class CompressionContext {
    private CompressionStrategy strategy;

    public CompressionContext(CompressionStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(CompressionStrategy strategy) {
        this.strategy = strategy;
    }

    public void createArchive(String fileName) {
        strategy.compress(fileName);
    }
}

public class SortingStrategyDemo4 {
    public static void main(String[] args) {
        CompressionContext context = new CompressionContext(new ZipCompressionStrategy());
        context.createArchive("project_docs");

        context.setStrategy(new RarCompressionStrategy());
        context.createArchive("images_folder");
    }
}
