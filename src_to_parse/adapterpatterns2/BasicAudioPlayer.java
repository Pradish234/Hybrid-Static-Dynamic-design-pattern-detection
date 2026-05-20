package adapterpatterns2;

public class BasicAudioPlayer implements MediaPlayer {
    @Override
    public void play(String fileName) {
        System.out.println("Playing MP3 file: " + fileName);
    }
}