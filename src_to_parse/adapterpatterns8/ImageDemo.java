package adapterpatterns8;

public class ImageDemo {
    public static void main(String[] args) {
        ImageViewer jpeg = new JpegViewer();
        jpeg.show("photo.jpg");

        ImageViewer png = new PngViewerAdapter(new LegacyPngLibrary());
        png.show("logo.png");
    }
}