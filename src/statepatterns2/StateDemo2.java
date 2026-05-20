package statepatterns2;

interface OrderState {
    void next(OrderContext ctx);
}

class NewOrderState implements OrderState {
    @Override
    public void next(OrderContext ctx) {
        System.out.println("New -> Processing");
        ctx.setState(new ProcessingState());
    }
}

class ProcessingState implements OrderState {
    @Override
    public void next(OrderContext ctx) {
        System.out.println("Processing -> Shipped");
        ctx.setState(new ShippedState());
    }
}

class ShippedState implements OrderState {
    @Override
    public void next(OrderContext ctx) {
        System.out.println("Order already shipped.");
    }
}

class OrderContext {

    private OrderState state;

    public OrderContext() {
        state = new NewOrderState();
        System.out.println("Initial state: New");
    }

    public void setState(OrderState state) {
        this.state = state;
    }

    public void advance() {
        state.next(this);
    }
}

public class StateDemo2 {
    public static void main(String[] args) {
        OrderContext order = new OrderContext();
        order.advance();
        order.advance();
        order.advance();
    }
}
