package bridgepatterns7;

public class UploadDemo {
    public static void main(String[] args) {
        FileUploader localUploader = new ImageUploader(new DiskStorage());
        localUploader.upload("pic1.png");

        FileUploader cloudUploader = new ImageUploader(new CloudStorage());
        cloudUploader.upload("pic2.png");
    }
}