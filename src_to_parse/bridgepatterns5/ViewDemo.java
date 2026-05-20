package bridgepatterns5;

public class ViewDemo {
    public static void main(String[] args) {
        View bookView = new SimpleView(new BookResource());
        bookView.show();

        View authorView = new SimpleView(new AuthorResource());
        authorView.show();
    }
}