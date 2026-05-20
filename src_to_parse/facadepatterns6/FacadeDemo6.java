package facadepatterns6;

class CartService {
    public void validateCart() {
        System.out.println("CartService: cart validated");
    }
}

class PaymentService {
    public void processPayment(String method, double amount) {
        System.out.println("PaymentService: processing " + method + " payment of " + amount);
    }
}

class ShippingService {
    public void arrangeShipping(String address) {
        System.out.println("ShippingService: shipping to " + address);
    }
}

class CheckoutFacade {
    private final CartService cartService;
    private final PaymentService paymentService;
    private final ShippingService shippingService;

    public CheckoutFacade(CartService cartService,
                          PaymentService paymentService,
                          ShippingService shippingService) {
        this.cartService = cartService;
        this.paymentService = paymentService;
        this.shippingService = shippingService;
    }

    public void checkout(String paymentMethod, double amount, String address) {
        System.out.println("=== Checkout process ===");
        cartService.validateCart();
        paymentService.processPayment(paymentMethod, amount);
        shippingService.arrangeShipping(address);
    }
}

public class FacadeDemo6 {
    public static void main(String[] args) {
        CartService cs = new CartService();
        PaymentService ps = new PaymentService();
        ShippingService ss = new ShippingService();

        CheckoutFacade facade = new CheckoutFacade(cs, ps, ss);
        facade.checkout("UPI", 1500.0, "Amritapuri, Kerala");
    }
}
