package facadepatterns5;

class Kitchen {
    public void prepareFood(String item) {
        System.out.println("Kitchen: preparing " + item);
    }
}

class Billing {
    public void generateBill(String item, double price) {
        System.out.println("Billing: bill generated for " + item + " Rs." + price);
    }
}

class Serving {
    public void serve(String item) {
        System.out.println("Serving: serving " + item + " to customer");
    }
}

class RestaurantFacade {
    private final Kitchen kitchen;
    private final Billing billing;
    private final Serving serving;

    public RestaurantFacade(Kitchen kitchen, Billing billing, Serving serving) {
        this.kitchen = kitchen;
        this.billing = billing;
        this.serving = serving;
    }

    public void placeOrder(String item, double price) {
        System.out.println("=== Placing order ===");
        kitchen.prepareFood(item);
        billing.generateBill(item, price);
        serving.serve(item);
    }
}

public class FacadeDemo5 {
    public static void main(String[] args) {
        Kitchen kitchen = new Kitchen();
        Billing billing = new Billing();
        Serving serving = new Serving();

        RestaurantFacade restaurant = new RestaurantFacade(kitchen, billing, serving);
        restaurant.placeOrder("Paneer Butter Masala", 220.0);
    }
}
