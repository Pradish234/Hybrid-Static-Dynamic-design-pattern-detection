package facadepatterns10;

class AudioDecoder {
    public void decodeAudio(String file) {
        System.out.println("AudioDecoder: decoding audio from " + file);
    }
}

class VideoDecoder {
    public void decodeVideo(String file) {
        System.out.println("VideoDecoder: decoding video from " + file);
    }
}

class Encoder {
    public void encodeToFormat(String format) {
        System.out.println("Encoder: encoding to format " + format);
    }
}

class MediaConverterFacade {
    private final AudioDecoder audioDecoder;
    private final VideoDecoder videoDecoder;
    private final Encoder encoder;

    public MediaConverterFacade(AudioDecoder audioDecoder,
                                VideoDecoder videoDecoder,
                                Encoder encoder) {
        this.audioDecoder = audioDecoder;
        this.videoDecoder = videoDecoder;
        this.encoder = encoder;
    }

    public void convertToMp4(String inputFile) {
        System.out.println("=== Converting media to MP4 ===");
        audioDecoder.decodeAudio(inputFile);
        videoDecoder.decodeVideo(inputFile);
        encoder.encodeToFormat("MP4");
    }
}

public class FacadeDemo10 {
    public static void main(String[] args) {
        AudioDecoder ad = new AudioDecoder();
        VideoDecoder vd = new VideoDecoder();
        Encoder enc = new Encoder();

        MediaConverterFacade facade = new MediaConverterFacade(ad, vd, enc);
        facade.convertToMp4("sample.mkv");
    }
}
