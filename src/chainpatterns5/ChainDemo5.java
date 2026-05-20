package chainpatterns5;

class PurchaseRequest {
    double amount;

    PurchaseRequest(double amount) {
        this.amount = amount;
    }
}

abstract class PurchaseApprover {
    protected PurchaseApprover next;

    public void setNext(PurchaseApprover next) {
        this.next = next;
    }

    public void approve(PurchaseRequest request) {
        if (!process(request) && next != null) {
            next.approve(request);
        }
    }

    protected abstract boolean process(PurchaseRequest request);
}

class Supervisor extends PurchaseApprover {
    protected boolean process(PurchaseRequest request) {
        if (request.amount <= 1000) {
            System.out.println("Supervisor approved purchase of " + request.amount);
            return true;
        }
        return false;
    }
}

class DepartmentHead extends PurchaseApprover {
    protected boolean process(PurchaseRequest request) {
        if (request.amount <= 5000) {
            System.out.println("DepartmentHead approved purchase of " + request.amount);
            return true;
        }
        return false;
    }
}

class CEO extends PurchaseApprover {
    protected boolean process(PurchaseRequest request) {
        System.out.println("CEO approved purchase of " + request.amount);
        return true;
    }
}

public class ChainDemo5 {
    public static void main(String[] args) {
        PurchaseApprover sup = new Supervisor();
        PurchaseApprover head = new DepartmentHead();
        PurchaseApprover ceo = new CEO();

        sup.setNext(head);
        head.setNext(ceo);

        sup.approve(new PurchaseRequest(300));
        sup.approve(new PurchaseRequest(3200));
        sup.approve(new PurchaseRequest(12000));
    }
}
