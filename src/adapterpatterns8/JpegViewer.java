package adapterpatterns8;

public class JpegViewer implements ImageViewer {
    @Override
    public void show(String fileName) {
        System.out.println("Showing JPEG image: " + fileName);
    }
}