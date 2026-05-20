package templatemethodpatterns2;

abstract class Beverage {
    public final void prepare() {
        boilWater();
        brew();
        pourInCup();
        addIngredients();
    }

    protected void boilWater() {
        System.out.println("Boiling water");
    }

    protected abstract void brew();
    protected abstract void addIngredients();

    protected void pourInCup() {
        System.out.println("Pouring into cup");
    }
}

class Tea extends Beverage {
    @Override
    protected void brew() {
        System.out.println("Steeping tea leaves");
    }

    @Override
    protected void addIngredients() {
        System.out.println("Adding lemon");
    }
}

class Coffee extends Beverage {
    @Override
    protected void brew() {
        System.out.println("Dripping coffee through filter");
    }

    @Override
    protected void addIngredients() {
        System.out.println("Adding sugar and milk");
    }
}

public class TemplateDemo2 {
    public static void main(String[] args) {
        Beverage tea = new Tea();
        tea.prepare();

        Beverage coffee = new Coffee();
        coffee.prepare();
    }
}
