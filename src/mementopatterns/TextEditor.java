package mementopatterns;

public class TextEditor {

    private StringBuilder content = new StringBuilder();

    public void type(String newText) {
        content.append(newText);
        System.out.println("Current content: \"" + content + "\"");
    }

    public String getContent() {
        return content.toString();
    }

    // create a snapshot of current state
    public Memento save() {
        System.out.println("Saving state \"" + content + "\" as Memento");
        return new Memento(content.toString());
    }

    // restore state from memento
    public void restore(Memento memento) {
        if (memento != null) {
            System.out.println("Restoring state to: \"" + memento.getSavedText() + "\"");
            this.content = new StringBuilder(memento.getSavedText());
        }
    }
}
