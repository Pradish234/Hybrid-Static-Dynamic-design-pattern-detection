package proxypatterns2;

interface Video {
    void play();
}

class RealVideo implements Video {

    private String url;

    public RealVideo(String url) {
        this.url = url;
        System.out.println("Connecting to URL: " + url);
    }

    @Override
    public void play() {
        System.out.println("Playing RealVideo: " + url);
    }
}

class ProxyVideo implements Video {

    private RealVideo realVideo;
    private String url;

    public ProxyVideo(String url) {
        this.url = url;
    }

    @Override
    public void play() {
        System.out.println("ProxyVideo: preparing to play video");

        if (realVideo == null) {
            realVideo = new RealVideo(url);
        }

        realVideo.play();
    }
}

public class ProxyDemo2 {

    public static void main(String[] args) {
        Video video = new ProxyVideo("http://example.com/video.mp4");
        video.play();
        video.play();
    }
}
