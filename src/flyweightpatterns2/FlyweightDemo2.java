package flyweightpatterns2;

import java.util.HashMap;
import java.util.Map;

interface Icon {
    void render(int x, int y);
}

class SaveIcon implements Icon {
    @Override
    public void render(int x, int y) {
        System.out.println("SaveIcon at (" + x + ", " + y + ")");
    }
}

class OpenIcon implements Icon {
    @Override
    public void render(int x, int y) {
        System.out.println("OpenIcon at (" + x + ", " + y + ")");
    }
}

class IconFactory {
    private final Map<String, Icon> cache = new HashMap<>();

    public Icon getIcon(String type) {
        Icon icon = cache.get(type);
        if (icon == null) {
            if ("save".equals(type)) {
                icon = new SaveIcon();
            } else if ("open".equals(type)) {
                icon = new OpenIcon();
            } else {
                // default
                icon = new SaveIcon();
            }
            cache.put(type, icon);
            System.out.println("Created new icon of type: " + type);
        }
        return icon;
    }
}

public class FlyweightDemo2 {
    public static void main(String[] args) {
        IconFactory factory = new IconFactory();

        Icon save1 = factory.getIcon("save");
        Icon save2 = factory.getIcon("save");
        Icon open1 = factory.getIcon("open");

        save1.render(0, 0);
        save2.render(10, 0);
        open1.render(20, 0);
    }
}
