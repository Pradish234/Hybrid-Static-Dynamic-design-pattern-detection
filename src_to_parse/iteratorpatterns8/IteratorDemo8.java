package iteratorpatterns8;

interface MyIterator {
    boolean hasNext();
    Object next();
}

interface MyCollection {
    MyIterator createIterator();
}

class PlaylistCollection implements MyCollection {

    private final String[] songs = {
            "Song A", "Song B", "Song C"
    };

    @Override
    public MyIterator createIterator() {
        return new PlaylistIterator(songs);
    }
}

class PlaylistIterator implements MyIterator {

    private final String[] songs;
    private int index = 0;

    public PlaylistIterator(String[] songs) {
        this.songs = songs;
    }

    @Override
    public boolean hasNext() {
        return index < songs.length;
    }

    @Override
    public Object next() {
        if (!hasNext()) {
            return null;
        }
        return songs[index++];
    }
}

public class IteratorDemo8 {

    public static void main(String[] args) {
        MyCollection playlist = new PlaylistCollection();
        MyIterator iterator = playlist.createIterator();

        System.out.println("Playlist:");
        while (iterator.hasNext()) {
            System.out.println("Playing: " + iterator.next());
        }
    }
}
