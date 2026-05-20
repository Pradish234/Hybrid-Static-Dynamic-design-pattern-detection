package statepatterns5;

interface VendingState {
    void insertCoin(VendingMachineContext ctx);
    void dispense(VendingMachineContext ctx);
}

class NoCoinState implements VendingState {
    @Override
    public void insertCoin(VendingMachineContext ctx) {
        System.out.println("NoCoin -> HasCoin");
        ctx.setState(new HasCoinState());
    }

    @Override
    public void dispense(VendingMachineContext ctx) {
        System.out.println("Insert coin first.");
    }
}

class HasCoinState implements VendingState {
    @Override
    public void insertCoin(VendingMachineContext ctx) {
        System.out.println("Coin already inserted.");
    }

    @Override
    public void dispense(VendingMachineContext ctx) {
        System.out.println("HasCoin -> Dispensing");
        ctx.setState(new DispensingState());
        ctx.dispense();
    }
}

class DispensingState implements VendingState {
    @Override
    public void insertCoin(VendingMachineContext ctx) {
        System.out.println("Wait, currently dispensing.");
    }

    @Override
    public void dispense(VendingMachineContext ctx) {
        System.out.println("Dispensing item...");
        ctx.setState(new NoCoinState());
    }
}

class VendingMachineContext {

    private VendingState state;

    public VendingMachineContext() {
        state = new NoCoinState();
        System.out.println("Initial state: NoCoin");
    }

    public void setState(VendingState state) {
        this.state = state;
    }

    public void insertCoin() {
        state.insertCoin(this);
    }

    public void dispense() {
        state.dispense(this);
    }
}

public class StateDemo5 {
    public static void main(String[] args) {
        VendingMachineContext vm = new VendingMachineContext();
        vm.dispense();
        vm.insertCoin();
        vm.dispense();
        vm.insertCoin();
        vm.dispense();
    }
}
