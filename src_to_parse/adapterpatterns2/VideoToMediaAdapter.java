package adapterpatterns2;

public class VideoToMediaAdapter implements MediaPlayer {

    private final LegacyVideoLibrary legacy;

    public VideoToMediaAdapter(LegacyVideoLibrary legacy) {
        this.legacy = legacy;
    }

    @Override
    public void play(String fileName) {
        legacy.playMp4(fileName);
    }
}