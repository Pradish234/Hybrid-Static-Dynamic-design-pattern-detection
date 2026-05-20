package adapterpatterns2;

public class MediaDemo {
    public static void main(String[] args) {
        MediaPlayer audio = new BasicAudioPlayer();
        audio.play("song.mp3");

        MediaPlayer video = new VideoToMediaAdapter(new LegacyVideoLibrary());
        video.play("movie.mp4");
    }
}