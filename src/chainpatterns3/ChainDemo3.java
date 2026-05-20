package chainpatterns3;

class DiscountRequest {
    double percentage;

    DiscountRequest(double percentage) {
        this.percentage = percentage;
    }
}

abstract class Approver {
    protected Approver next;

    public void setNext(Approver next) {
        this.next = next;
    }

    public void approve(DiscountRequest request) {
        if (!process(request) && next != null) {
            next.approve(request);
        }
    }

    protected abstract boolean process(DiscountRequest request);
}

class SalesRep extends Approver {
    protected boolean process(DiscountRequest request) {
        if (request.percentage <= 5) {
            System.out.println("SalesRep approved " + request.percentage + "% discount");
            return true;
        }
        return false;
    }
}

class Manager extends Approver {
    protected boolean process(DiscountRequest request) {
        if (request.percentage <= 15) {
            System.out.println("Manager approved " + request.percentage + "% discount");
            return true;
        }
        return false;
    }
}

class Director extends Approver {
    protected boolean process(DiscountRequest request) {
        if (request.percentage <= 30) {
            System.out.println("Director approved " + request.percentage + "% discount");
            return true;
        }
        System.out.println("Discount " + request.percentage + "% rejected");
        return true;
    }
}

public class ChainDemo3 {
    public static void main(String[] args) {
        Approver rep = new SalesRep();
        Approver manager = new Manager();
        Approver director = new Director();

        rep.setNext(manager);
        manager.setNext(director);

        rep.approve(new DiscountRequest(3));
        rep.approve(new DiscountRequest(10));
        rep.approve(new DiscountRequest(25));
        rep.approve(new DiscountRequest(40));
    }
}
