package adapterpatterns8;

public class PngViewerAdapter implements ImageViewer {

    private final LegacyPngLibrary pngLib;

    public PngViewerAdapter(LegacyPngLibrary pngLib) {
        this.pngLib = pngLib;
    }

    @Override
    public void show(String fileName) {
        pngLib.displayPng(fileName);
    }
}