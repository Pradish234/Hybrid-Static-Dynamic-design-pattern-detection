package compositepatterns9;

import java.util.ArrayList;
import java.util.List;

interface Component {
    void operation();
}

class Leaf implements Component {
    private final String songName;

    Leaf(String songName) {
        this.songName = songName;
    }

    public void operation() {
        System.out.println("Playing song: " + songName);
    }
}

class CompositeNode implements Component {
    private final String playlistName;
    private final List<Component> entries = new ArrayList<>();

    CompositeNode(String playlistName) {
        this.playlistName = playlistName;
    }

    public void add(Component c) {
        entries.add(c);
    }

    public void operation() {
        System.out.println("Playlist: " + playlistName);
        for (Component c : entries) {
            c.operation();
        }
    }
}

public class CompositeDemo9 {
    public static void main(String[] args) {
        CompositeNode playlist = new CompositeNode("Favourites");
        CompositeNode rock = new CompositeNode("Rock");
        CompositeNode chill = new CompositeNode("Chill");

        Leaf s1 = new Leaf("Song A");
        Leaf s2 = new Leaf("Song B");
        Leaf s3 = new Leaf("Song C");

        rock.add(s1);
        rock.add(s2);
        chill.add(s3);

        playlist.add(rock);
        playlist.add(chill);

        playlist.operation();
    }
}
