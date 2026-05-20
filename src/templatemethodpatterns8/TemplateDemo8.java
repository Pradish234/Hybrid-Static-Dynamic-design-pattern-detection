package templatemethodpatterns8;

abstract class DocumentExporter {
    public final void export() {
        loadContent();
        convertFormat();
        saveToFile();
    }

    protected abstract void loadContent();
    protected abstract void convertFormat();

    protected void saveToFile() {
        System.out.println("Saving document to file.");
    }
}

class WordExporter extends DocumentExporter {
    @Override
    protected void loadContent() {
        System.out.println("Loading content for Word document.");
    }

    @Override
    protected void convertFormat() {
        System.out.println("Converting content to DOCX format.");
    }
}

class MarkdownExporter extends DocumentExporter {
    @Override
    protected void loadContent() {
        System.out.println("Loading content for Markdown document.");
    }

    @Override
    protected void convertFormat() {
        System.out.println("Converting content to Markdown syntax.");
    }
}

public class TemplateDemo8 {
    public static void main(String[] args) {
        DocumentExporter word = new WordExporter();
        word.export();

        DocumentExporter markdown = new MarkdownExporter();
        markdown.export();
    }
}
