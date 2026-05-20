package SortingStrategyDemo9;

interface ImageExportStrategy {
    void export(String fileName);
}

class PngExportStrategy implements ImageExportStrategy {
    @Override
    public void export(String fileName) {
        System.out.println("Exporting " + fileName + " as PNG");
    }
}

class JpegExportStrategy implements ImageExportStrategy {
    @Override
    public void export(String fileName) {
        System.out.println("Exporting " + fileName + " as JPEG");
    }
}

class ImageEditorContext {
    private ImageExportStrategy strategy;

    public ImageEditorContext(ImageExportStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(ImageExportStrategy strategy) {
        this.strategy = strategy;
    }

    public void exportImage(String fileName) {
        strategy.export(fileName);
    }
}

public class SortingStrategyDemo9 {
    public static void main(String[] args) {
        ImageEditorContext context = new ImageEditorContext(new PngExportStrategy());
        context.exportImage("diagram");

        context.setStrategy(new JpegExportStrategy());
        context.exportImage("photo");
    }
}
