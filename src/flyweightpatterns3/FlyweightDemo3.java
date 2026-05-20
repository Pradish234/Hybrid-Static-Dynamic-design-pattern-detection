package flyweightpatterns3;

import java.util.HashMap;
import java.util.Map;

interface TreeType {
    void draw(int x, int y);
}

class PineTree implements TreeType {
    @Override
    public void draw(int x, int y) {
        System.out.println("PineTree at (" + x + ", " + y + ")");
    }
}

class OakTree implements TreeType {
    @Override
    public void draw(int x, int y) {
        System.out.println("OakTree at (" + x + ", " + y + ")");
    }
}

class TreeFactory {
    private final Map<String, TreeType> cache = new HashMap<>();

    public TreeType getTree(String kind) {
        TreeType type = cache.get(kind);
        if (type == null) {
            if ("pine".equals(kind)) {
                type = new PineTree();
            } else {
                type = new OakTree();
            }
            cache.put(kind, type);
            System.out.println("Created new TreeType: " + kind);
        }
        return type;
    }
}

public class FlyweightDemo3 {
    public static void main(String[] args) {
        TreeFactory factory = new TreeFactory();

        TreeType pine1 = factory.getTree("pine");
        TreeType pine2 = factory.getTree("pine");
        TreeType oak1 = factory.getTree("oak");

        pine1.draw(1, 1);
        pine2.draw(2, 3);
        oak1.draw(5, 5);
    }
}
