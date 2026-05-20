package builderpatterns;

import java.util.ArrayList;
import java.util.List;

public class Meal {

    private final List<Item> items = new ArrayList<>();

    public void addItem(Item item) {
        if (item != null) {
            items.add(item);
        }
    }

    public float getCost() {
        float cost = 0.0f;
        for (Item item : items) {
            cost += item.price();
        }
        return cost;
    }

    public void showItems() {
        System.out.println("Meal items:");
        for (Item item : items) {
            System.out.println("  - " + item.toString());
        }
        System.out.println("Total cost: " + getCost());
    }
}
