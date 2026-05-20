package mementopatterns;

public class Memento {

    private final String text;  // saved state

    public Memento(String text) {
        this.text = text;
    }

    public String getSavedText() {
        return text;
    }
}
